package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraAlternativa {
    private Long chequeraAlternativaId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;

    @Builder.Default
    private String titulo = "";

    @Builder.Default
    private int cuotas = 0;
}
