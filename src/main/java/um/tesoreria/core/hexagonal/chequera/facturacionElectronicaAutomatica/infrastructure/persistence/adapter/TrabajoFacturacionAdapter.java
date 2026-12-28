package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.IntentoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.TrabajoFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.TrabajoFacturacionRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity.TrabajoFacturacionEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.mapper.TrabajoFacturacionMapper;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository.JpaIntentoFacturacionRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository.JpaTrabajoFacturacionRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TrabajoFacturacionAdapter implements TrabajoFacturacionRepository {

    private static final List<EstadoTrabajoFacturacion> RECLAMABLES = List.of(
            EstadoTrabajoFacturacion.PENDIENTE,
            EstadoTrabajoFacturacion.ERROR_TRANSITORIO);

    private final JpaTrabajoFacturacionRepository repository;
    private final JpaIntentoFacturacionRepository intentoRepository;
    private final TrabajoFacturacionMapper mapper;

    @Override
    public Optional<TrabajoFacturacion> findByTrabajoId(Long trabajoId) {
        return repository.findById(trabajoId).map(mapper::toDomain);
    }

    @Override
    public Optional<TrabajoFacturacion> findByChequeraPagoId(Long chequeraPagoId) {
        return repository.findByChequeraPagoId(chequeraPagoId).map(mapper::toDomain);
    }

    @Override
    public boolean existsByChequeraPagoId(Long chequeraPagoId) {
        return repository.existsByChequeraPagoId(chequeraPagoId);
    }

    @Override
    public Set<Long> findChequeraPagoIdsEnCola(List<Long> chequeraPagoIds) {
        if (chequeraPagoIds == null || chequeraPagoIds.isEmpty()) {
            return Set.of();
        }
        return repository.findAllByChequeraPagoIdIn(chequeraPagoIds).stream()
                .map(TrabajoFacturacionEntity::getChequeraPagoId)
                .collect(Collectors.toSet());
    }

    @Override
    public TrabajoFacturacion save(TrabajoFacturacion trabajo) {
        return mapper.toDomain(repository.save(mapper.toEntity(trabajo)));
    }

    @Override
    public List<TrabajoFacturacion> saveAll(List<TrabajoFacturacion> trabajos) {
        return repository.saveAll(trabajos.stream().map(mapper::toEntity).toList()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public Optional<TrabajoFacturacion> reclamarSiguiente(OffsetDateTime ahora, OffsetDateTime leaseHasta) {
        return repository.findFirstByEstadoInAndProximoIntentoLessThanEqualOrderByTrabajoIdAsc(RECLAMABLES, ahora)
                .map(entity -> {
                    entity.setEstado(EstadoTrabajoFacturacion.EN_PROCESO);
                    entity.setIntentos(entity.getIntentos() + 1);
                    entity.setHeartbeat(ahora);
                    entity.setLeaseHasta(leaseHasta);
                    return mapper.toDomain(repository.saveAndFlush(entity));
                });
    }

    @Override
    public Optional<TrabajoFacturacion> findWithLockByTrabajoId(Long trabajoId) {
        return repository.findWithLockByTrabajoId(trabajoId).map(mapper::toDomain);
    }

    @Override
    public List<TrabajoFacturacion> findEnProcesoConLeaseVencido(OffsetDateTime limite) {
        return repository.findAllByEstadoAndLeaseHastaBefore(EstadoTrabajoFacturacion.EN_PROCESO, limite).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return repository.count();
    }

    @Override
    public long countByEstado(EstadoTrabajoFacturacion estado) {
        return repository.countByEstado(estado);
    }

    @Override
    public long countByEstadoIn(List<EstadoTrabajoFacturacion> estados) {
        return repository.countByEstadoIn(estados);
    }

    @Override
    public List<TrabajoFacturacion> findAllByEstadoIn(List<EstadoTrabajoFacturacion> estados) {
        return repository.findAllByEstadoInOrderByTrabajoIdAsc(estados).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Optional<TrabajoFacturacion> findUltimoEmitido() {
        return repository.findFirstByEstadoOrderByEmitidoDesc(EstadoTrabajoFacturacion.EMITIDA).map(mapper::toDomain);
    }

    @Override
    public List<TrabajoFacturacion> findPagina(EstadoTrabajoFacturacion estado, int offset, int limite) {
        int tamano = Math.max(1, limite);
        int pagina = Math.max(0, offset) / tamano;
        Pageable pageable = PageRequest.of(pagina, tamano);
        Page<TrabajoFacturacionEntity> page = estado == null
                ? repository.findAllByOrderByTrabajoIdDesc(pageable)
                : repository.findAllByEstadoOrderByTrabajoIdDesc(estado, pageable);
        return page.getContent().stream().map(mapper::toDomain).toList();
    }

    @Override
    public long countIntentosByTrabajoId(Long trabajoId) {
        return intentoRepository.countByTrabajoId(trabajoId);
    }

    @Override
    public IntentoFacturacion saveIntento(IntentoFacturacion intento) {
        return mapper.toDomain(intentoRepository.save(mapper.toEntity(intento)));
    }

    @Override
    public Optional<IntentoFacturacion> findUltimoIntento(Long trabajoId) {
        return intentoRepository.findFirstByTrabajoIdOrderByNumeroIntentoDesc(trabajoId).map(mapper::toDomain);
    }
}
