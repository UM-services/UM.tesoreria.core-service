package um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SpoterDataDto {
    private Long spoterDataId;
    private BigDecimal personaId;
    private Integer documentoId;
    @Builder.Default
    private String apellido = "";
    @Builder.Default
    private String nombre = "";
    private Integer facultadId;
    private Integer geograficaId;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    @Builder.Default
    private String emailPersonal = "";
    @Builder.Default
    private String celular = "";
    @Builder.Default
    private byte status = 0;
    @Builder.Default
    private String message = "";
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer alternativaId;
}
