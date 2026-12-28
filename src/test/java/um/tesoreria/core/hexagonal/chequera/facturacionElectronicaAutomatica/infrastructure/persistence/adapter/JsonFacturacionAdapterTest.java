package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonFacturacionAdapterTest {

    private final JsonFacturacionAdapter adapter = new JsonFacturacionAdapter(new ObjectMapper());

    @Test
    void serializaNullComoNull() {
        assertThat(adapter.serializar(null)).isNull();
    }

    @Test
    void serializaJsonCompactoConObjectMapperInyectado() {
        Map<String, Object> valor = new LinkedHashMap<>();
        valor.put("tipoAfip", 1);
        valor.put("numero", 123);

        assertThat(adapter.serializar(valor)).isEqualTo("{\"tipoAfip\":1,\"numero\":123}");
    }

    @Test
    void propagaErrorDeSerializacionComoIllegalStateException() {
        Object invalido = new Object() {
            public Object getSelf() {
                return this;
            }
        };

        assertThatThrownBy(() -> adapter.serializar(invalido))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No se pudo serializar el valor de facturación");
    }
}
