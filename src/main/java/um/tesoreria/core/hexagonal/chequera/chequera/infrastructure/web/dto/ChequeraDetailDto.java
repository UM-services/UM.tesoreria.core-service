package um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraDetailDto {
    private PersonaDto persona;
    private LectivoDto lectivo;
    private FacultadDto facultad;
    private List<ChequeraSerieDto> chequeraSeries;
}
