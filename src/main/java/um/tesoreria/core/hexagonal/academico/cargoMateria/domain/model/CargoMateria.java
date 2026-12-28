package um.tesoreria.core.hexagonal.academico.cargoMateria.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CargoMateria {
    private Integer cargomateriaId;

    @Builder.Default
    private String nombre = "";

    @Builder.Default
    private int precedencia = 0;
}
