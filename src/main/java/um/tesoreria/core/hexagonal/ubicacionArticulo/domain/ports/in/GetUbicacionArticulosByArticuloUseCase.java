package um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloDetalle;
import java.util.List;
public interface GetUbicacionArticulosByArticuloUseCase {
    List<UbicacionArticuloDetalle> getByArticuloId(Long articuloId);
}
