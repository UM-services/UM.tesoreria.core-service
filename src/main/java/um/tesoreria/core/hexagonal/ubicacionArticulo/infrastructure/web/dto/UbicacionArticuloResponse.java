package um.tesoreria.core.hexagonal.ubicacionArticulo.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloCuenta;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloUbicacion;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UbicacionArticuloResponse {
    private Long ubicacionArticuloId;
    private Integer ubicacionId;
    private Long articuloId;
    private BigDecimal numeroCuenta;
    private UbicacionArticuloUbicacion ubicacion;
    private UbicacionArticuloArticulo articulo;
    private UbicacionArticuloCuenta cuenta;
}
