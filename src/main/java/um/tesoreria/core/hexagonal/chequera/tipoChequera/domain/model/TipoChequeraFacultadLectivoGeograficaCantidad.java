package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequeraFacultadLectivoGeograficaCantidad {

    private String uniqueId;
    private Integer facultadId;
    private Integer lectivoId;
    private Integer geograficaId;
    private Integer tipoChequeraId;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private int cantidad = 0;

}
