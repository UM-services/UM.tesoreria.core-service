package um.tesoreria.core.hexagonal.contable.contabilidad.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorMovimientoData {

    private Long proveedorMovimientoId;
    private OffsetDateTime fechaComprobante;
    private List<ProveedorArticuloData> proveedorArticulos;

}
