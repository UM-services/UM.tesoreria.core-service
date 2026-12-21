package um.tesoreria.core.hexagonal.cobranza.debitoTipo.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebitoTipo {
    private Integer debitoTipoId;

    @Builder.Default
    private String nombre = "";
}
