package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArancelCalculoSemestre {
    private Integer curso;
    private Integer cantidad;
    private Integer cursa;
    private Integer limite;
    private TipoArancel tipo;
}
