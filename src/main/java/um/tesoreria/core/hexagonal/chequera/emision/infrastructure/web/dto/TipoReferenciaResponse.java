package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto;

import java.math.BigDecimal;

public record TipoReferenciaResponse(
        Integer tipoChequeraId,
        String nombre,
        String sede,
        Integer alternativaId,
        BigDecimal valor,
        boolean disponible) {
}
