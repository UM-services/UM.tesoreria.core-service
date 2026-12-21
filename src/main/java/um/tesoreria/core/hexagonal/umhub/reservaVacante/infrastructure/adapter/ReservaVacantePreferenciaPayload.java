package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.adapter;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Payload que se envía a tesoreria-mercadopago-service al crear la preferencia de una reserva.
 * Conserva los nombres de campos y el formato de fechas que serializaba el modelo de dominio
 * anterior sin contaminar el dominio con anotaciones Jackson.
 */
public record ReservaVacantePreferenciaPayload(
        UUID reservaVacanteId,
        Long personaUniqueId,
        UUID campanhaId,
        String estado,
        BigDecimal importe,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
        OffsetDateTime vencimiento,
        Boolean notificacionPago,
        CampanhaPreferenciaPayload campanha,
        PersonaPreferenciaPayload persona,
        DomicilioPreferenciaPayload domicilio,
        LocalDateTime created,
        LocalDateTime updated) {

    public record CampanhaPreferenciaPayload(
            UUID campanhaId,
            String nombre,
            Byte activa,
            BigDecimal valorReserva,
            LocalDateTime created) {
    }

    public record PersonaPreferenciaPayload(
            Long uniqueId,
            BigDecimal personaId,
            Integer documentoId,
            String apellido,
            String nombre,
            String sexo,
            Byte primero,
            String cuit,
            String cbu,
            String password,
            Byte hpum,
            String numeroPrefijo,
            String numeroPosfijo,
            Long guaraniPersona) {
    }

    public record DomicilioPreferenciaPayload(
            Long domicilioId,
            BigDecimal personaId,
            Integer documentoId,
            @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
            OffsetDateTime fecha,
            String calle,
            String puerta,
            String piso,
            String dpto,
            String telefono,
            String movil,
            String observaciones,
            String codigoPostal,
            Integer facultadId,
            Integer provinciaId,
            Integer localidadId,
            String emailPersonal,
            String emailInstitucional,
            String laboral,
            String emailPagador) {
    }
}
