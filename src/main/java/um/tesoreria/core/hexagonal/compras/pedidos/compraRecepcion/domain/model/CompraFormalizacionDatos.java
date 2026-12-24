package um.tesoreria.core.hexagonal.compras.pedidos.compraRecepcion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompraFormalizacionDatos {

    private Long compraFormalizacionId;
    private String numero;
    private String numeroExterno;
    private Integer ejercicioId;
    private LocalDateTime fecha;
    private Integer proveedorId;
    private BigDecimal monto;
    private String moneda;
    @Builder.Default
    private List<CompraFormalizacionItemDatos> items = new ArrayList<>();

}
