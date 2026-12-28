package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LectivoAlternativaResponse {
    private Long lectivoAlternativaId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer tipoChequeraId;
    private Integer productoId;
    private Integer alternativaId;
    private String titulo;
    private Integer cuotas;
    private Integer descuentoPagoTermino;
}
