package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectivoAlternativa {
    private Long lectivoAlternativaId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private Integer productoId;
    private Integer alternativaId;

    @Builder.Default
    private String titulo = "";

    @Builder.Default
    private Integer cuotas = 0;

    @Builder.Default
    private Integer descuentoPagoTermino = 0;
}
