package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Copia local de un tipo de chequera usada por la emisión.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequeraEmision {

    private Integer tipoChequeraId;
    private String nombre;
    private Integer geograficaId;
    private Integer claseChequeraId;
    private String emailCopia;
    private String sede;
}
