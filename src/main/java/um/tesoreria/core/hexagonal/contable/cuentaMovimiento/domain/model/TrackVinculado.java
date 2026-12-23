package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model;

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
public class TrackVinculado {
    private Long trackId;
    private String descripcion;
}
