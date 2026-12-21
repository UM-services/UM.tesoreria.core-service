package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model;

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
public class TipoPagoFechaAcreditacion {

    private String uniqueId;
    private Integer tipoPagoId;
    private OffsetDateTime fechaAcreditacion;
}
