package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filtro de una corrida masiva de P.A.
 *
 * <p>Los valores nulos significan "sin filtro": el servicio resuelve el lectivo corriente y recorre
 * todas las facultades/sedes del padrón de activos.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PoliticaArancelariaFiltro {

    private Integer lectivoId;
    private Integer facultadId;
    private Integer geograficaId;
    private Boolean dryRun;
}
