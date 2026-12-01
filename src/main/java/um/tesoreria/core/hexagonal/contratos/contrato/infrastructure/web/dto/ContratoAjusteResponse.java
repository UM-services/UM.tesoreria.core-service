package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record ContratoAjusteResponse(
        OffsetDateTime referencia,
        BigDecimal porcentaje,
        List<Item> items,
        BigDecimal totalAntes,
        BigDecimal totalDespues,
        int cantidad) {

    public record Item(
            Long contratoId,
            BigDecimal personaId,
            Integer documentoId,
            Integer facultadId,
            Integer geograficaId,
            OffsetDateTime desde,
            OffsetDateTime hasta,
            BigDecimal canonActual,
            BigDecimal canonSinAjuste,
            BigDecimal canonNuevo) {
    }

    public static ContratoAjusteResponse of(um.tesoreria.core.hexagonal.contratos.contrato.domain.model.AjusteContrato ajuste) {
        List<Item> items = ajuste.items().stream()
                .map(item -> new Item(item.contratoId(), item.personaId(), item.documentoId(),
                        item.facultadId(), item.geograficaId(), item.desde(), item.hasta(),
                        item.canonActual(), item.canonSinAjuste(), item.canonNuevo()))
                .toList();
        return new ContratoAjusteResponse(ajuste.referencia(), ajuste.porcentaje(), items,
                ajuste.totalAntes(), ajuste.totalDespues(), items.size());
    }
}
