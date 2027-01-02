package um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValorReferencia;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.mapper.ProveedorValorMapper;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.infrastructure.persistence.repository.JpaProveedorValorRepository;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaProveedorValorRepositoryAdapter implements ProveedorValorRepository {

    private final JpaProveedorValorRepository jpaProveedorValorRepository;
    private final ProveedorValorMapper proveedorValorMapper;

    @Override
    public List<ProveedorValor> findAllByProveedorMovimientoId(Long proveedorMovimientoId) {
        return jpaProveedorValorRepository.findAllByProveedorMovimientoIdOrderByOrdenAsc(proveedorMovimientoId)
                .stream()
                .map(proveedorValorMapper::toDomain)
                .toList();
    }

    @Override
    public List<ProveedorValorReferencia> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds) {
        if (proveedorMovimientoIds == null || proveedorMovimientoIds.isEmpty()) {
            return List.of();
        }
        return jpaProveedorValorRepository.findAllByProveedorMovimientoIdIn(proveedorMovimientoIds);
    }

    @Override
    public List<ProveedorValor> findAllByValorMovimientoId(Long valorMovimientoId) {
        return jpaProveedorValorRepository.findAllByValorMovimientoId(valorMovimientoId).stream()
                .map(proveedorValorMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<ProveedorValor> findFirstByValorMovimientoId(Long valorMovimientoId) {
        return jpaProveedorValorRepository.findFirstByValorMovimientoId(valorMovimientoId)
                .map(proveedorValorMapper::toDomain);
    }

    @Override
    public Optional<ProveedorValor> findFirstByProveedorMovimientoIdOrderByOrdenDesc(Long proveedorMovimientoId) {
        return jpaProveedorValorRepository.findFirstByProveedorMovimientoIdOrderByOrdenDesc(proveedorMovimientoId)
                .map(proveedorValorMapper::toDomain);
    }

    @Override
    public Optional<ProveedorValor> findByProveedorValorId(Long proveedorValorId) {
        return jpaProveedorValorRepository.findByProveedorValorId(proveedorValorId)
                .map(proveedorValorMapper::toDomain);
    }

    @Override
    public List<ProveedorValor> findAllByIdIn(List<Long> proveedorValorIds) {
        return jpaProveedorValorRepository.findAllById(proveedorValorIds).stream()
                .map(proveedorValorMapper::toDomain)
                .toList();
    }

    @Override
    public ProveedorValor save(ProveedorValor proveedorValor) {
        return proveedorValorMapper.toDomain(
                jpaProveedorValorRepository.save(proveedorValorMapper.toEntity(proveedorValor))
        );
    }

    @Override
    public void deleteByProveedorValorId(Long proveedorValorId) {
        jpaProveedorValorRepository.deleteByProveedorValorId(proveedorValorId);
    }

    @Override
    public void deleteAllByProveedorValorIdIn(List<Long> proveedorValorIds) {
        if (proveedorValorIds != null && !proveedorValorIds.isEmpty()) {
            jpaProveedorValorRepository.deleteAllByProveedorValorIdIn(proveedorValorIds);
        }
    }
}
