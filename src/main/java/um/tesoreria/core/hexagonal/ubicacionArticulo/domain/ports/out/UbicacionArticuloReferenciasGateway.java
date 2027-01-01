package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.out;

import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloCuenta;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloDetalle;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloUbicacion;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface UbicacionArticuloReferenciasGateway {
    Optional<UbicacionArticuloUbicacion> findUbicacion(Integer ubicacionId);

    Optional<UbicacionArticuloArticulo> findArticulo(Long articuloId);

    Optional<UbicacionArticuloCuenta> findCuenta(BigDecimal numeroCuenta);

    UbicacionArticuloDetalle completar(UbicacionArticulo ubicacionArticulo);

    List<UbicacionArticuloDetalle> completar(List<UbicacionArticulo> ubicacionArticulos);
}
