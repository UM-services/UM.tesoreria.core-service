package um.tesoreria.core.hexagonal.gestion.escrituraHistorial.infrastructure.serialization;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.core.JacksonException;
import tools.jackson.core.JsonGenerator;
import tools.jackson.core.StreamWriteFeature;
import tools.jackson.databind.BeanDescription;
import tools.jackson.databind.JavaType;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.SerializationConfig;
import tools.jackson.databind.SerializationContext;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.ValueSerializer;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;
import tools.jackson.databind.ser.ValueSerializerModifier;
import tools.jackson.databind.ser.std.StdSerializer;
import tools.jackson.databind.type.CollectionLikeType;
import tools.jackson.databind.type.CollectionType;
import tools.jackson.databind.type.MapLikeType;
import tools.jackson.databind.type.MapType;
import jakarta.persistence.Entity;
import org.hibernate.collection.spi.PersistentCollection;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.gestion.escrituraHistorial.domain.ports.out.EscrituraValorSerializer;

/**
 * Serializa estados a JSON compacto. Null → NULL (alta sin anterior / baja sin posterior).
 * Fechas en ISO-8601, decimales sin notación científica y claves ordenadas: el historial no se
 * reescribe, así que el formato queda fijo para siempre. Las claves de un {@code Map} solo pueden
 * ser texto, enteros, enums o booleanos: al ordenarlas, dos claves que comparan igual
 * ({@code BigDecimal} 1.0 y 1.00) se pisarían sin aviso.
 */
@Component
public class JacksonEscrituraValorSerializer implements EscrituraValorSerializer {

    private final ObjectMapper objectMapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            // Módulos explícitos: una dependencia nueva no puede cambiar el JSON de filas que no se reescriben
            .addModule(new SimpleModule().setSerializerModifier(new RechazaPersistentes()))
            // ISO-8601: java.time ya viene integrado en Jackson 3, sin JavaTimeModule
            .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN)
            // Dos claves distintas que salen con el mismo nombre en el JSON perderían una entrada al leerlo
            .enable(StreamWriteFeature.STRICT_DUPLICATE_DETECTION)
            .enable(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY)
            .enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
            // Un valor sin propiedades debe fallar, no guardarse como "{}"
            .enable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
            .build();

    @Override
    public String serialize(Object valor) {
        if (valor == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(valor);
        } catch (RuntimeException e) {
            for (Throwable t = e; t != null; t = t.getCause()) {
                if (t instanceof ValorRechazado rechazo) {
                    throw new IllegalArgumentException(rechazo.getMessage());
                }
                if (t instanceof JacksonException je && je.getOriginalMessage() != null
                        && je.getOriginalMessage().startsWith("Duplicate ")) {
                    // Sin el nombre de la clave: puede ser un valor del estado
                    throw new IllegalArgumentException("El valor de historial tiene claves que se repiten en el JSON ("
                            + valor.getClass().getSimpleName() + ")");
                }
            }
            // Sin el mensaje ni la causa original: pueden traer valores del estado
            throw new IllegalArgumentException("No se pudo serializar el valor de historial ("
                    + valor.getClass().getSimpleName() + ": " + e.getClass().getSimpleName() + ")");
        }
    }

    /**
     * Una entidad administrada, un proxy lazy o una colección de Hibernate se pisan con el save del
     * caller o cargan relaciones: el historial guardaría el estado nuevo como anterior. Se rechazan
     * en cualquier nivel del valor, no solo en la raíz.
     */
    private static final class RechazaPersistentes extends ValueSerializerModifier {

        @Override
        public ValueSerializer<?> modifySerializer(
                SerializationConfig config, BeanDescription.Supplier desc, ValueSerializer<?> serializer) {
            return esPersistente(desc.getBeanClass()) ? new Rechazo(desc.getBeanClass()) : serializer;
        }

        @Override
        public ValueSerializer<?> modifyCollectionSerializer(
                SerializationConfig config, CollectionType type, BeanDescription.Supplier desc, ValueSerializer<?> serializer) {
            return esPersistente(desc.getBeanClass()) ? new Rechazo(desc.getBeanClass()) : serializer;
        }

        @Override
        public ValueSerializer<?> modifyCollectionLikeSerializer(
                SerializationConfig config, CollectionLikeType type, BeanDescription.Supplier desc, ValueSerializer<?> serializer) {
            return esPersistente(desc.getBeanClass()) ? new Rechazo(desc.getBeanClass()) : serializer;
        }

        // PersistentMap y PersistentSortedMap pasan por acá, no por modifyCollectionSerializer
        @Override
        public ValueSerializer<?> modifyMapSerializer(
                SerializationConfig config, MapType type, BeanDescription.Supplier desc, ValueSerializer<?> serializer) {
            return esPersistente(desc.getBeanClass()) ? new Rechazo(desc.getBeanClass()) : serializer;
        }

        @Override
        public ValueSerializer<?> modifyMapLikeSerializer(
                SerializationConfig config, MapLikeType type, BeanDescription.Supplier desc, ValueSerializer<?> serializer) {
            return esPersistente(desc.getBeanClass()) ? new Rechazo(desc.getBeanClass()) : serializer;
        }

        // Las claves no pasan por los demás métodos: sin esto una entidad como clave se guardaría con su toString()
        @Override
        public ValueSerializer<?> modifyKeySerializer(
                SerializationConfig config, JavaType keyType, BeanDescription.Supplier desc, ValueSerializer<?> serializer) {
            return new ClaveControlada(serializer);
        }

        private static boolean esPersistente(Class<?> tipo) {
            return tipo.isAnnotationPresent(Entity.class)
                    || HibernateProxy.class.isAssignableFrom(tipo)
                    || PersistentCollection.class.isAssignableFrom(tipo);
        }
    }

    private static final class ClaveControlada extends StdSerializer<Object> {

        private final ValueSerializer<Object> delegado;

        @SuppressWarnings("unchecked")
        private ClaveControlada(ValueSerializer<?> delegado) {
            super(Object.class);
            this.delegado = (ValueSerializer<Object>) delegado;
        }

        @Override
        public void serialize(Object clave, JsonGenerator gen, SerializationContext provider) {
            if (!clavePermitida(clave)) {
                throw new ValorRechazado("Clave de Map no permitida en el historial ("
                        + clave.getClass().getSimpleName() + "): usar texto, enteros, enums o booleanos");
            }
            delegado.serialize(clave, gen, provider);
        }

        private static boolean clavePermitida(Object clave) {
            return clave instanceof String || clave instanceof Character || clave instanceof Boolean
                    || clave instanceof Enum<?>
                    || clave instanceof Integer || clave instanceof Long || clave instanceof Short
                    || clave instanceof Byte || clave instanceof java.math.BigInteger;
        }
    }

    private static final class Rechazo extends StdSerializer<Object> {

        private final Class<?> tipo;

        private Rechazo(Class<?> tipo) {
            super(Object.class);
            this.tipo = tipo;
        }

        @Override
        public void serialize(Object value, JsonGenerator gen, SerializationContext provider) {
            throw new ValorRechazado("El historial recibe una copia del estado, no la entidad JPA " + tipo.getSimpleName());
        }
    }

    /** Rechazo propio, con un mensaje que no incluye valores del estado. */
    private static final class ValorRechazado extends RuntimeException {

        private ValorRechazado(String mensaje) {
            super(mensaje);
        }
    }
}
