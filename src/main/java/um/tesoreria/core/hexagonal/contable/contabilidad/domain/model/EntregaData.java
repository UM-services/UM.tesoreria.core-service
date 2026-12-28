package um.tesoreria.core.hexagonal.contable.contabilidad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntregaData {

    private Long entregaId;
    private OffsetDateTime fechaContable;
    private Integer ordenContable;

}
