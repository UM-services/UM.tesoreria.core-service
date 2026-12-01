package um.tesoreria.core.service.facade;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import um.tesoreria.core.model.ContratoFactura;

/**
 * Resultado del archivo Santander de contratados: datos de la corrida, aceptados, rechazos
 * y —sólo al generar— el contenido del archivo. Las facturas a persistir y los bytes no se
 * serializan.
 */
public record ContratoAcreditacion(
        OffsetDateTime referencia,
        Integer envio,
        Integer anho,
        Integer mes,
        List<Aceptado> aceptados,
        List<Rechazo> rechazos,
        BigDecimal total,
        int cantidad,
        @JsonIgnore byte[] contenido) {

    public record Aceptado(
            Long uniqueId,
            BigDecimal personaId,
            Integer documentoId,
            String apellidoNombre,
            long numBeneficiario,
            String cuil,
            String cbu,
            BigDecimal importe,
            String cbuPersistido,
            @JsonIgnore List<ContratoFactura> facturas) {
    }

    public record Rechazo(
            Long uniqueId,
            BigDecimal personaId,
            Integer documentoId,
            String apellidoNombre,
            String motivo) {
    }
}
