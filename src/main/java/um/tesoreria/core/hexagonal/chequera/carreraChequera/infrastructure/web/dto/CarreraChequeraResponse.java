package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarreraChequeraResponse {
    private Long carreraChequeraId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    private Integer claseChequeraId;
    private int curso;
    private Integer geograficaId;
    private Integer tipoChequeraId;
}
