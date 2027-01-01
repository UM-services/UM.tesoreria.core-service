package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in;

import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloDetalle;

public interface SaveUbicacionArticuloUseCase {
    UbicacionArticuloDetalle save(UbicacionArticulo ubicacionArticulo);
}
