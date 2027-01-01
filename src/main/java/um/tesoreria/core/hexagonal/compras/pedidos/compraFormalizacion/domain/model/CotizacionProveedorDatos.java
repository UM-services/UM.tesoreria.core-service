package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotizacionProveedorDatos {

    private Long compraCotizacionProveedorId;
    private Integer proveedorId;
    private String moneda;
    private String condicionPago;
    private String plazoEntrega;
    private String garantia;
    @Builder.Default
    private List<CotizacionPrecioDatos> items = new ArrayList<>();

}
