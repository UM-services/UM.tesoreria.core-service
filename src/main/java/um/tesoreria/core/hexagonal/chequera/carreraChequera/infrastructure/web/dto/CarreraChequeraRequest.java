package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarreraChequeraRequest {
    private Integer facultadId;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    private Integer claseChequeraId;
    @Builder.Default
    private int curso = 0;
    private Integer geograficaId;
    private Integer tipoChequeraId;
}
