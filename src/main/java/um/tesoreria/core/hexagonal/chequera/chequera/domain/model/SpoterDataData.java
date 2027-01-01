package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpoterDataData {

    private Long spoterDataId;
    private BigDecimal personaId;
    private Integer documentoId;
    private String apellido;
    private String nombre;
    private Integer facultadId;
    private Integer geograficaId;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    private String emailPersonal;
    private String celular;
    private byte status;
    private String message;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer alternativaId;

}
