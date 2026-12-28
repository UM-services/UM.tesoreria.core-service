package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraAlternativaReemplazo {
    private Long chequeraAlternativaReemplazoId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    @Builder.Default
    private String titulo = "";
    @Builder.Default
    private Integer cuotas = 0;
}
