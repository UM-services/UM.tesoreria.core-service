package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CargoMateriaResponse {
    private Integer cargomateriaId;
    private String nombre;
    private int precedencia;
}
