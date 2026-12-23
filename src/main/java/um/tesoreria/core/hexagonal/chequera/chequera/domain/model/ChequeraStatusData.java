package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraStatusData {

    private PersonaData persona;
    private LectivoData lectivo;
    private FacultadData facultad;
    private List<ChequeraSerieDetalleData> chequeraSeries;

}
