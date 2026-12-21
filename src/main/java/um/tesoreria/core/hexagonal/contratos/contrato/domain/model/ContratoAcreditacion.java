package um.tesoreria.core.hexagonal.contratos.contrato.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record ContratoAcreditacion(
        OffsetDateTime referencia,
        Integer envio,
        Integer anho,
        Integer mes,
        List<Aceptado> aceptados,
        List<Rechazo> rechazos,
        BigDecimal total,
        int cantidad,
        byte[] contenido) {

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
            List<ContratoFactura> facturas) {
    }

    public record Rechazo(
            Long uniqueId,
            BigDecimal personaId,
            Integer documentoId,
            String apellidoNombre,
            String motivo) {
    }
}
