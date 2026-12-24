package um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedor.application.exception.ProveedorConflictoException;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.Proveedor;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorCuit;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorCuenta;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorDatosFacturaPendiente;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorNombre;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorPagina;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorSearch;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.out.ProveedorRepository;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.entity.ProveedorEntity;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.mapper.ProveedorMapper;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.repository.JpaProveedorRepository;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.persistence.repository.JpaProveedorSearchRepository;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Component
@RequiredArgsConstructor
public class JpaProveedorRepositoryAdapter implements ProveedorRepository {

    private final JpaProveedorRepository jpaProveedorRepository;
    private final JpaProveedorSearchRepository jpaProveedorSearchRepository;
    private final ProveedorMapper proveedorMapper;
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;

    @Override
    public Proveedor create(Proveedor proveedor) {
        ProveedorEntity entity = proveedorMapper.toEntity(proveedor);
        ProveedorEntity savedEntity = jpaProveedorRepository.save(entity);
        return proveedorMapper.toDomainModel(savedEntity);
    }

    @Override
    public Optional<Proveedor> findByProveedorId(Integer proveedorId) {
        return jpaProveedorRepository.findByProveedorId(proveedorId)
                .map(this::map);
    }

    @Override
    public Optional<Proveedor> findByCuit(String cuit) {
        return jpaProveedorRepository.findFirstByCuitOrderByProveedorIdAsc(cuit)
                .map(this::map);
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
                .map(this::map);
    }

    @Override
    public List<Proveedor> findAll() {
        return mapAll(jpaProveedorRepository.findAll());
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
    public ProveedorPagina findAllPaginated(int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("razonSocial").ascending());
        Page<ProveedorEntity> entityPage = jpaProveedorRepository.findAll(pageRequest);
        List<Proveedor> domainList = mapAll(entityPage.getContent());
        return new ProveedorPagina(domainList, entityPage.getTotalElements(), entityPage.getTotalPages(),
                entityPage.getNumber(), entityPage.getSize());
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

    private Proveedor map(ProveedorEntity entity) {
        if (entity == null) {
            return null;
        }
        Proveedor domain = proveedorMapper.toDomainModel(entity);
        domain.setCuenta(cuenta(entity.getNumeroCuenta()));
        return domain;
    }

    private List<Proveedor> mapAll(List<ProveedorEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        List<BigDecimal> numeros = entities.stream()
                .map(ProveedorEntity::getNumeroCuenta)
                .filter(numero -> numero != null)
                .distinct()
                .toList();
        Map<BigDecimal, ProveedorCuenta> cuentas = numeros.isEmpty() ? Map.of()
                : getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(new ArrayList<>(numeros)).stream()
                        .collect(Collectors.toMap(cuenta -> cuenta.getNumeroCuenta(),
                                cuenta -> ProveedorCuenta.builder()
                                        .numeroCuenta(cuenta.getNumeroCuenta())
                                        .nombre(cuenta.getNombre())
                                        .integradora(cuenta.getIntegradora())
                                        .grado(cuenta.getGrado())
                                        .grado1(cuenta.getGrado1())
                                        .grado2(cuenta.getGrado2())
                                        .grado3(cuenta.getGrado3())
                                        .grado4(cuenta.getGrado4())
                                        .geograficaId(cuenta.getGeograficaId())
                                        .fechaBloqueo(cuenta.getFechaBloqueo())
                                        .visible(cuenta.getVisible())
                                        .cuentaContableId(cuenta.getCuentaContableId())
                                        .created(cuenta.getCreated())
                                        .updated(cuenta.getUpdated())
                                        .build(),
                                (a, b) -> a));
        return entities.stream()
                .map(entity -> {
                    Proveedor domain = proveedorMapper.toDomainModel(entity);
                    domain.setCuenta(cuentas.get(entity.getNumeroCuenta()));
                    return domain;
                })
                .toList();
    }

    private ProveedorCuenta cuenta(BigDecimal numeroCuenta) {
        if (numeroCuenta == null) {
            return null;
        }
        return getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(List.of(numeroCuenta)).stream()
                .findFirst()
                .map(cuenta -> ProveedorCuenta.builder()
                        .numeroCuenta(cuenta.getNumeroCuenta())
                        .nombre(cuenta.getNombre())
                        .integradora(cuenta.getIntegradora())
                        .grado(cuenta.getGrado())
                        .grado1(cuenta.getGrado1())
                        .grado2(cuenta.getGrado2())
                        .grado3(cuenta.getGrado3())
                        .grado4(cuenta.getGrado4())
                        .geograficaId(cuenta.getGeograficaId())
                        .fechaBloqueo(cuenta.getFechaBloqueo())
                        .visible(cuenta.getVisible())
                        .cuentaContableId(cuenta.getCuentaContableId())
                        .created(cuenta.getCreated())
                        .updated(cuenta.getUpdated())
                        .build())
                .orElse(null);
    }

}
