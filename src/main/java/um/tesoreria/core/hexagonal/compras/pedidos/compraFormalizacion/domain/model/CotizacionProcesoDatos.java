package um.tesoreria.core.hexagonal.compras.pedidos.compraFormalizacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CotizacionProcesoDatos {

    private Long compraCotizacionId;
    private String numero;
    private Integer ejercicioId;
    private LocalDateTime fecha;
    @Builder.Default
    private List<CotizacionItemDatos> items = new ArrayList<>();
    @Builder.Default
    private List<CotizacionProveedorDatos> proveedores = new ArrayList<>();

}
