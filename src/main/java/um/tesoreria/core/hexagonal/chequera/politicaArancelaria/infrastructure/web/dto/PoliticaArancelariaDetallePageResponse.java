package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Página de detalle de una corrida. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaDetallePageResponse {

    private List<PoliticaArancelariaDetalleResponse> items;
    private boolean hasMore;
    private Long nextAfterDetalleId;
}
