package um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedor.application.exception.ProveedorConflictoException;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.Proveedor;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorCuit;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorDatosFacturaPendiente;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorNombre;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorSearch;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.out.ProveedorRepository;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.entity.ProveedorEntity;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.mapper.ProveedorMapper;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.repository.JpaProveedorRepository;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.repository.JpaProveedorSearchRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import um.tesoreria.core.model.PaginatedResponse;


@Component
@RequiredArgsConstructor
public class JpaProveedorRepositoryAdapter implements ProveedorRepository {

    private final JpaProveedorRepository jpaProveedorRepository;
    private final JpaProveedorSearchRepository jpaProveedorSearchRepository;
    private final ProveedorMapper proveedorMapper;

    @Override
    public Proveedor create(Proveedor proveedor) {
        ProveedorEntity entity = proveedorMapper.toEntity(proveedor);
        ProveedorEntity savedEntity = jpaProveedorRepository.save(entity);
        return proveedorMapper.toDomainModel(savedEntity);
    }

    @Override
    public Optional<Proveedor> findByProveedorId(Integer proveedorId) {
        return jpaProveedorRepository.findByProveedorId(proveedorId)
                .map(proveedorMapper::toDomainModel);
    }

    @Override
    public Optional<Proveedor> findByCuit(String cuit) {
        return jpaProveedorRepository.findFirstByCuitOrderByProveedorIdAsc(cuit)
                .map(proveedorMapper::toDomainModel);
    }

    @Override
    public boolean existsOtroConCuit(String cuit, Integer excluirProveedorId) {
        if (excluirProveedorId == null) {
            return jpaProveedorRepository.existsByCuit(cuit);
        }
        return jpaProveedorRepository.existsByCuitAndProveedorIdNot(cuit, excluirProveedorId);
    }

    @Override
    public Optional<Proveedor> findLast() {
        return jpaProveedorRepository.findTopByOrderByProveedorIdDesc()
                .map(proveedorMapper::toDomainModel);
    }

    @Override
    public List<Proveedor> findAll() {
        return jpaProveedorRepository.findAll().stream()
                .map(proveedorMapper::toDomainModel)
                .collect(Collectors.toList());
    }

    @Override
    public List<ProveedorNombre> findNombresByProveedorIdIn(Collection<Integer> proveedorIds) {
        return jpaProveedorRepository.findAllByProveedorIdIn(proveedorIds).stream()
                .map(p -> new ProveedorNombre(p.getProveedorId(), p.getRazonSocial(),
                        ProveedorCuit.sinDato(p.getCuit()) ? null : ProveedorCuit.clave(p.getCuit())))
                .toList();
    }

    @Override
    public List<ProveedorDatosFacturaPendiente> findDatosFacturaPendienteByProveedorIdIn(Collection<Integer> proveedorIds) {
        if (proveedorIds == null || proveedorIds.isEmpty()) return List.of();
        return jpaProveedorRepository.findAllByProveedorIdIn(proveedorIds).stream()
                .map(p -> new ProveedorDatosFacturaPendiente(p.getProveedorId(), p.getRazonSocial(),
                        p.getCuit(), p.getCbu()))
                .toList();
    }

    @Override
    public PaginatedResponse<Proveedor> findAllPaginated(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("razonSocial").ascending());
        Page<ProveedorEntity> entityPage = jpaProveedorRepository.findAll(pageRequest);
        List<Proveedor> domainList = entityPage.getContent().stream()
                .map(proveedorMapper::toDomainModel)
                .collect(Collectors.toList());
        return new PaginatedResponse<>(domainList, entityPage.getTotalElements(), entityPage.getTotalPages(), entityPage.getNumber(), entityPage.getSize());
    }

    @Override
    public List<ProveedorSearch> findAllByStrings(List<String> conditions) {
        return jpaProveedorSearchRepository.findAllByStrings(conditions).stream()
                .map(proveedorMapper::toSearchDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Proveedor> update(Integer proveedorId, Proveedor proveedor) {
        return jpaProveedorRepository.findByProveedorId(proveedorId).map(existingEntity -> {
            ProveedorEntity entityToSave = proveedorMapper.toEntity(proveedor);
            entityToSave.setProveedorId(proveedorId);
            ProveedorEntity updatedEntity = jpaProveedorRepository.save(entityToSave);
            return proveedorMapper.toDomainModel(updatedEntity);
        });
    }

    @Override
    public boolean deleteById(Integer proveedorId) {
        if (!jpaProveedorRepository.existsById(proveedorId)) {
            return false;
        }
        try {
            jpaProveedorRepository.deleteById(proveedorId);
            // Fuerza el DELETE dentro de la transacción para capturar acá la FK RESTRICT si un
            // registro nuevo referenció al proveedor después de la consulta previa (carrera).
            jpaProveedorRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ProveedorConflictoException(
                    "No se puede eliminar el proveedor: tiene registros asociados.");
        }
        return true;
    }
}