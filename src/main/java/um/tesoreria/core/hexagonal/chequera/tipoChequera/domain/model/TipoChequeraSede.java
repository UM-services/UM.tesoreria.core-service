package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequeraSede {
    private Integer tipoChequeraId;
    private String nombre;
    private Integer geograficaId;
    private String sede;
    private Integer claseChequeraId;
}
