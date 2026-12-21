package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in;

import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloDetalle;
import java.util.Optional;

public interface GetUbicacionArticuloUseCase {
    Optional<UbicacionArticuloDetalle> getByUbicacionAndArticulo(Integer ubicacionId, Long articuloId);
}
