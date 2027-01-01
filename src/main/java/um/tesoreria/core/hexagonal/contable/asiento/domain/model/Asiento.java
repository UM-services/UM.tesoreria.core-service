package um.tesoreria.core.hexagonal.contable.asiento.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Asiento {
    private Long asientoId;
    private OffsetDateTime fecha;
    private Integer orden;
    private String vinculo;
    private OffsetDateTime fechaContra;
    private Integer ordenContra;
    private Long trackId;
}
