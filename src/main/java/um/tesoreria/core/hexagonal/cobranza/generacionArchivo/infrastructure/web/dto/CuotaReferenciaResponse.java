package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record CuotaReferenciaResponse(
        Long chequeraId,
        Integer facultadId,
        String facultadNombre,
        Integer tipoChequeraId,
        String tipoChequeraNombre,
        Long chequeraSerieId,
        String geograficaNombre,
        String lectivoNombre,
        BigDecimal personaId,
        Integer documentoId,
        String personaNombre,
        Integer productoId,
        String productoNombre,
        Integer alternativaId,
        Integer cuotaId,
        Integer mes,
        Integer anho,
        OffsetDateTime vencimiento1,
        BigDecimal importe1,
        String codigoBarras) {
}
