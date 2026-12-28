package um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoriaContratado {
    private Integer categoriaId;

    @Builder.Default
    private String nombre = "";

    @Builder.Default
    private BigDecimal importe = BigDecimal.ZERO;
}
