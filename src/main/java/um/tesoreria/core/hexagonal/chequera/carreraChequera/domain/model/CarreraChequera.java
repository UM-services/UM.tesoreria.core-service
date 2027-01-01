package um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarreraChequera {
    private Long carreraChequeraId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer planId;
    private Integer carreraId;
    private Integer claseChequeraId;

    @Builder.Default
    private int curso = 0;
    private Integer geograficaId;
    private Integer tipoChequeraId;

    public String getCarreraKey() {
        return facultadId + "." + planId + "." + carreraId;
    }
}
