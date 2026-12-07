package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import java.util.List;

/** Página de detalle de una corrida. */
public record PoliticaArancelariaDetallePage(
        List<PoliticaArancelariaDetalle> items,
        boolean hasMore,
        Long nextAfterDetalleId) {
}
