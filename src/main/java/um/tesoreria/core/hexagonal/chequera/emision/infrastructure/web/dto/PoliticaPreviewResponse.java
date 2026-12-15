package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto;

import java.util.List;

public record PoliticaPreviewResponse(
        boolean requiereSeleccionReferencia,
        boolean puedeElegirReferencia,
        String motivo,
        ReferenciaCuotaResponse referenciaActual,
        List<TipoReferenciaResponse> tiposReferencia) {
}
