package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GeneracionTipoChequera {
    private Integer tipoChequeraId;
    private String nombre;
    private Integer geograficaId;
    private Integer claseChequeraId;
}
