package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionArticuloDetalle {
    private Long ubicacionArticuloId;
    private Integer ubicacionId;
    private Long articuloId;
    private BigDecimal numeroCuenta;
    private UbicacionArticuloUbicacion ubicacion;
    private UbicacionArticuloArticulo articulo;
    private UbicacionArticuloCuenta cuenta;
}
