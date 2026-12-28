package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.MercadoPagoContext;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.model.PreferenciaPatch;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextRepository;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.out.MercadoPagoContextoReferenciaGateway;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.entity.MercadoPagoContextEntity;
import um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.persistence.mapper.MercadoPagoContextMapper;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaMercadoPagoContextRepositoryAdapter implements MercadoPagoContextRepository {

    private final JpaMercadoPagoContextRepository repository;
    private final MercadoPagoContextMapper mapper;
    private final MercadoPagoContextoReferenciaGateway referenciaGateway;

    private MercadoPagoContext map(MercadoPagoContextEntity entity) {
        return enrich(mapper.toDomainModel(entity));
    }

    private MercadoPagoContext enrich(MercadoPagoContext domain) {
        if (domain == null) {
            return null;
        }
        if (domain.getChequeraCuotaId() != null) {
            referenciaGateway.findChequeraCuota(domain.getChequeraCuotaId())
                    .ifPresent(domain::setChequeraCuota);
        }
        if (domain.getReservaVacanteId() != null) {
            referenciaGateway.findReservaVacante(domain.getReservaVacanteId())
                    .ifPresent(domain::setReservaVacante);
        }
        return domain;
    }

    @Override
    public List<MercadoPagoContext> findAllByChequeraCuotaIdAndActivo(Long chequeraCuotaId, Byte activo) {
        return repository.findAllByChequeraCuotaIdAndActivo(chequeraCuotaId, activo)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<MercadoPagoContext> findAllByChequeraCuotaIdInAndActivo(List<Long> chequeraCuotaIds, Byte activo) {
        return repository.findAllByChequeraCuotaIdInAndActivo(chequeraCuotaIds, activo)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<MercadoPagoContext> findAllByActivoAndFechaVencimientoBetween(Byte activo, OffsetDateTime desde, OffsetDateTime hasta) {
        return repository.findAllByActivoAndFechaVencimientoBetween(activo, desde, hasta)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<MercadoPagoContext> findRenovaciones(OffsetDateTime desde, OffsetDateTime hastaExclusivo, boolean reintentos, OffsetDateTime afterFecha, Long afterId, int size) {
        return repository.findRenovaciones(desde, hastaExclusivo, reintentos, afterFecha, afterId, size)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public List<Long> findChequeraCuotaIdsWithMultipleActiveContexts() {
        return repository.findChequeraCuotaIdsWithMultipleActiveContexts();
    }

    @Override
    public List<MercadoPagoContext> findPendientesCambio(Long afterId, int size) {
        return repository.findPendientesCambio(afterId, size)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public long countPendientesCambio() {
        return repository.countPendientesCambio();
    }

    @Override
    public Optional<MercadoPagoContext> updatePreferencia(PreferenciaPatch datos, Long mercadoPagoContextId) {
        return repository.findByMercadoPagoContextId(mercadoPagoContextId)
                .map(entity -> {
                    if (datos.fechaVencimiento() != null) {
                        entity.setFechaVencimiento(datos.fechaVencimiento());
                    }
                    if (datos.importe() != null) {
                        entity.setImporte(datos.importe());
                    }
                    if (datos.preferenceId() != null) {
                        entity.setPreferenceId(datos.preferenceId());
                    }
                    if (datos.preference() != null) {
                        entity.setPreference(datos.preference());
                    }
                    if (datos.initPoint() != null) {
                        entity.setInitPoint(datos.initPoint());
                    }
                    if (datos.changed() != null) {
                        entity.setChanged(datos.changed());
                    }
                    if (datos.lastVencimientoUpdated() != null) {
                        entity.setLastVencimientoUpdated(datos.lastVencimientoUpdated());
                    }
                    return map(repository.save(entity));
                });
    }

    @Override
    public Optional<MercadoPagoContext> findByMercadoPagoContextId(Long mercadoPagoContextId) {
        return repository.findByMercadoPagoContextId(mercadoPagoContextId)
                .map(this::map);
    }

    @Override
    public Optional<MercadoPagoContext> findByChequeraCuotaIdAndActivo(Long chequeraCuotaId, Byte activo) {
        return repository.findByChequeraCuotaIdAndActivo(chequeraCuotaId, activo)
                .map(this::map);
    }

    @Override
    public Optional<MercadoPagoContext> findByReservaVacanteIdAndActivo(UUID reservaVacanteId, Byte activo) {
        return repository.findByReservaVacanteId(reservaVacanteId)
                .map(this::map);
    }

    @Override
    public List<MercadoPagoContext> findAllByStatusAndChequeraPagoIdIsNull(String status) {
        return repository.findAllByStatusAndChequeraPagoIdIsNull(status)
                .stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Override
    public MercadoPagoContext save(MercadoPagoContext context) {
        MercadoPagoContextEntity entity = mapper.toEntity(context);
        MercadoPagoContextEntity saved = repository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public List<MercadoPagoContext> saveAll(List<MercadoPagoContext> contexts) {
        List<MercadoPagoContextEntity> entities = contexts.stream()
                .map(mapper::toEntity)
                .collect(Collectors.toList());
        List<MercadoPagoContextEntity> saved = repository.saveAll(entities);
        return saved.stream()
                .map(mapper::toDomainModel)
                .collect(Collectors.toList());
    }
}
