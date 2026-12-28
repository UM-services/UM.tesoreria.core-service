package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FacultadSedeChequeraResponse {

    private Integer facultadId;
    private String facultad;
    private Integer geograficaId;
    private String geografica;
    private Long cantidad;

}
