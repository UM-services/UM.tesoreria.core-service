package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.exception.ProveedorArticuloTrackException;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticuloTrack;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloTrackRepository;

import java.util.List;

@Service("comprasProveedorArticuloTrackService")
@RequiredArgsConstructor
public class ProveedorArticuloTrackService {

    private final ProveedorArticuloTrackRepository repository;

    public List<ProveedorArticuloTrack> findAllByProveedorArticuloId(Long proveedorArticuloId) {
        return repository.findAllByProveedorArticuloId(proveedorArticuloId);
    }

    public ProveedorArticuloTrack add(ProveedorArticuloTrack proveedorArticuloTrack) {
        return repository.save(proveedorArticuloTrack);
    }

    public ProveedorArticuloTrack update(ProveedorArticuloTrack newProveedorArticuloTrack,
                                         Long proveedorArticuloTrackId) {
        ProveedorArticuloTrack actual = repository.findById(proveedorArticuloTrackId)
                .orElseThrow(() -> new ProveedorArticuloTrackException(proveedorArticuloTrackId));
        actual.setProveedorMovimientoId(newProveedorArticuloTrack.getProveedorMovimientoId());
        actual.setProveedorArticuloId(newProveedorArticuloTrack.getProveedorArticuloId());
        actual.setTrackId(newProveedorArticuloTrack.getTrackId());
        actual.setImporte(newProveedorArticuloTrack.getImporte());
        return repository.save(actual);
    }

    public void deleteAllByProveedorArticuloIdAndTrackId(Long proveedorArticuloId, Long trackId) {
        repository.deleteAllByProveedorArticuloIdAndTrackId(proveedorArticuloId, trackId);
    }

    public void deleteAllByProveedorArticuloTrackIdIn(List<Long> proveedorArticuloTrackIds) {
        repository.deleteAllByIdIn(proveedorArticuloTrackIds);
    }

    public void deleteAllByProveedorArticuloIdIn(List<Long> proveedorArticuloIds) {
        repository.deleteAllByProveedorArticuloIdIn(proveedorArticuloIds);
    }

    public void deleteAll(List<ProveedorArticuloTrack> tracks) {
        repository.deleteAll(tracks);
    }
}
