package um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticuloTrack;

import java.util.List;
import java.util.Optional;

public interface ProveedorArticuloTrackRepository {

    List<ProveedorArticuloTrack> findAllByProveedorArticuloId(Long proveedorArticuloId);

    Optional<ProveedorArticuloTrack> findById(Long proveedorArticuloTrackId);

    ProveedorArticuloTrack save(ProveedorArticuloTrack proveedorArticuloTrack);

    void deleteAllByProveedorArticuloIdAndTrackId(Long proveedorArticuloId, Long trackId);

    void deleteAllByIdIn(List<Long> proveedorArticuloTrackIds);

    void deleteAllByProveedorArticuloIdIn(List<Long> proveedorArticuloIds);

    void deleteAll(List<ProveedorArticuloTrack> tracks);
}
