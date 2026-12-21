package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticuloTrack;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.out.ProveedorArticuloTrackRepository;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.mapper.ProveedorArticuloTrackMapper;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.persistence.repository.JpaProveedorArticuloTrackRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaProveedorArticuloTrackRepositoryAdapter implements ProveedorArticuloTrackRepository {

    private final JpaProveedorArticuloTrackRepository jpaRepository;
    private final ProveedorArticuloTrackMapper mapper;

    @Override
    public List<ProveedorArticuloTrack> findAllByProveedorArticuloId(Long proveedorArticuloId) {
        return jpaRepository.findAllByProveedorArticuloId(proveedorArticuloId).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ProveedorArticuloTrack> findById(Long proveedorArticuloTrackId) {
        return jpaRepository.findById(proveedorArticuloTrackId).map(mapper::toDomain);
    }

    @Override
    public ProveedorArticuloTrack save(ProveedorArticuloTrack proveedorArticuloTrack) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(proveedorArticuloTrack)));
    }

    @Override
    public void deleteAllByProveedorArticuloIdAndTrackId(Long proveedorArticuloId, Long trackId) {
        jpaRepository.deleteAllByProveedorArticuloIdAndTrackId(proveedorArticuloId, trackId);
    }

    @Override
    public void deleteAllByIdIn(List<Long> proveedorArticuloTrackIds) {
        if (proveedorArticuloTrackIds == null || proveedorArticuloTrackIds.isEmpty()) return;
        proveedorArticuloTrackIds.forEach(jpaRepository::deleteById);
    }

    @Override
    public void deleteAllByProveedorArticuloIdIn(List<Long> proveedorArticuloIds) {
        jpaRepository.deleteAllByProveedorArticuloIdIn(proveedorArticuloIds);
    }

    @Override
    public void deleteAll(List<ProveedorArticuloTrack> tracks) {
        if (tracks == null || tracks.isEmpty()) return;
        jpaRepository.deleteAll(tracks.stream().map(mapper::toEntity).toList());
    }
}
