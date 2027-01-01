package um.tesoreria.core.hexagonal.modulo.domain.model;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Modulo {
    private Integer moduloId;

    @Builder.Default
    private String nombre = "";
}
