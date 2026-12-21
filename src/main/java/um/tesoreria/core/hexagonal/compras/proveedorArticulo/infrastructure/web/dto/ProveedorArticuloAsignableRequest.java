package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProveedorArticuloAsignableRequest {
    private List<Long> proveedorMovimientoIds;
    private Boolean asignables = true;
}
