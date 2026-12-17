package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionConflictException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.exception.EnvioFacturacionNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ResumenEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.entity.EnvioFacturacionEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.mapper.EnvioFacturacionMapper;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.repository.EnvioFacturacionCriteriaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.repository.JpaEnvioFacturacionRepository;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EnvioFacturacionRepositoryAdapter implements EnvioFacturacionRepository {

    private static final List<EstadoEnvioFacturacion> PENDIENTES = List.of(
            EstadoEnvioFacturacion.PENDIENTE, EstadoEnvioFacturacion.ERROR_TRANSITORIO);
    private static final List<EstadoEnvioFacturacion> CON_ERROR = List.of(
            EstadoEnvioFacturacion.ERROR_TRANSITORIO, EstadoEnvioFacturacion.ERROR_DEFINITIVO);

    private final JpaEnvioFacturacionRepository repository;
    private final EnvioFacturacionCriteriaRepository criteriaRepository;
    private final EnvioFacturacionMapper mapper;

    @Override
    @Transactional
    public void crearPendientes(List<Long> facturacionElectronicaIds) {
        if (facturacionElectronicaIds == null || facturacionElectronicaIds.isEmpty()) {
            return;
        }
        Set<Long> ids = new HashSet<>(facturacionElectronicaIds);
        Set<Long> existentes = new HashSet<>();
        repository.findAllById(ids).forEach(entity -> existentes.add(entity.getFacturacionElectronicaId()));
        List<EnvioFacturacionEntity> faltantes = ids.stream()
                .filter(id -> id != null && !existentes.contains(id))
                .map(id -> EnvioFacturacionEntity.builder()
                        .facturacionElectronicaId(id)
                        .estado(EstadoEnvioFacturacion.PENDIENTE)
                        .intentos(0)
                        .prioridad(0)
                        .build())
                .toList();
        if (!faltantes.isEmpty()) {
            repository.saveAll(faltantes);
        }
    }

    @Override
    @Transactional
    public List<EnvioFacturacion> reclamar(int lote, long leaseSegundos, OffsetDateTime ahora) {
        List<Long> candidatos = criteriaRepository.findReclamables(lote, ahora);
        List<EnvioFacturacion> reclamados = new ArrayList<>();
        for (Long id : candidatos) {
            if (reclamados.size() >= lote) {
                break;
            }
            Optional<EnvioFacturacionEntity> optional = repository.findWithLockByFacturacionElectronicaId(id);
            if (optional.isEmpty()) {
                continue;
            }
            EnvioFacturacionEntity entity = optional.get();
            if (!esReclamable(entity, ahora)) {
                continue;
            }
            entity.setEstado(EstadoEnvioFacturacion.ENVIANDO);
            entity.setIntentos(entity.getIntentos() + 1);
            entity.setProximoIntento(null);
            entity.setLeaseHasta(ahora.plusSeconds(leaseSegundos));
            entity.setLeaseToken(UUID.randomUUID().toString());
            entity.setPrioridad(0);
            reclamados.add(mapper.toDomain(repository.save(entity)));
        }
        return reclamados;
    }

    @Override
    @Transactional
    public EnvioFacturacion registrarResultado(Long facturacionElectronicaId, String leaseToken,
                                               EstadoEnvioFacturacion estado, String errorCodigo,
                                               String errorMensaje, OffsetDateTime proximoIntento,
                                               OffsetDateTime ahora) {
        EnvioFacturacionEntity entity = repository.findWithLockByFacturacionElectronicaId(facturacionElectronicaId)
                .orElseThrow(() -> new EnvioFacturacionNotFoundException(
                        "No se encontró el envío de la facturación electrónica " + facturacionElectronicaId));
        if (entity.getEstado() != EstadoEnvioFacturacion.ENVIANDO
                || entity.getLeaseToken() == null
                || !entity.getLeaseToken().equals(leaseToken)) {
            throw new EnvioFacturacionConflictException(
                    "El envío " + facturacionElectronicaId + " ya no pertenece a este lease");
        }
        switch (estado) {
            case ENVIADA -> {
                entity.setEstado(EstadoEnvioFacturacion.ENVIADA);
                entity.setEnviadoAt(ahora);
                entity.setErrorCodigo(null);
                entity.setErrorMensaje(null);
                entity.setProximoIntento(null);
            }
            case ERROR_TRANSITORIO -> {
                entity.setEstado(EstadoEnvioFacturacion.ERROR_TRANSITORIO);
                entity.setErrorCodigo(errorCodigo);
                entity.setErrorMensaje(errorMensaje);
                entity.setProximoIntento(proximoIntento);
            }
            case ERROR_DEFINITIVO -> {
                entity.setEstado(EstadoEnvioFacturacion.ERROR_DEFINITIVO);
                entity.setErrorCodigo(errorCodigo);
                entity.setErrorMensaje(errorMensaje);
                entity.setProximoIntento(null);
            }
            default -> throw new EnvioFacturacionConflictException("Estado de resultado inválido: " + estado);
        }
        entity.setLeaseHasta(null);
        entity.setLeaseToken(null);
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    @Transactional
    public EnvioFacturacion reenviar(Long facturacionElectronicaId, OffsetDateTime ahora) {
        Optional<EnvioFacturacionEntity> optional =
                repository.findWithLockByFacturacionElectronicaId(facturacionElectronicaId);
        EnvioFacturacionEntity entity;
        if (optional.isEmpty()) {
            entity = EnvioFacturacionEntity.builder()
                    .facturacionElectronicaId(facturacionElectronicaId)
                    .estado(EstadoEnvioFacturacion.PENDIENTE)
                    .intentos(0)
                    .prioridad(0)
                    .build();
        } else {
            entity = optional.get();
            if (entity.getEstado() == EstadoEnvioFacturacion.ENVIANDO) {
                throw new EnvioFacturacionConflictException(
                        "El recibo " + facturacionElectronicaId + " se está enviando en este momento");
            }
        }
        entity.setEstado(EstadoEnvioFacturacion.PENDIENTE);
        entity.setIntentos(0);
        entity.setPrioridad(1);
        entity.setProximoIntento(ahora);
        entity.setLeaseHasta(null);
        entity.setLeaseToken(null);
        entity.setErrorCodigo(null);
        entity.setErrorMensaje(null);
        entity.setEnviadoAt(null);
        return mapper.toDomain(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnvioFacturacion> findByFacturacionElectronicaIds(List<Long> facturacionElectronicaIds) {
        if (facturacionElectronicaIds == null || facturacionElectronicaIds.isEmpty()) {
            return List.of();
        }
        return repository.findAllByFacturacionElectronicaIdIn(facturacionElectronicaIds).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenEnvioFacturacion resumen() {
        List<EstadoEnvioFacturacion> errores = CON_ERROR;
        List<EnvioFacturacion> ultimosErrores = repository
                .findTop10ByEstadoInOrderByUpdatedDesc(errores).stream()
                .map(mapper::toDomain)
                .toList();
        return ResumenEnvioFacturacion.builder()
                .total(repository.count())
                .pendientes(repository.countByEstado(EstadoEnvioFacturacion.PENDIENTE))
                .enviando(repository.countByEstado(EstadoEnvioFacturacion.ENVIANDO))
                .enviadas(repository.countByEstado(EstadoEnvioFacturacion.ENVIADA))
                .errorTransitorio(repository.countByEstado(EstadoEnvioFacturacion.ERROR_TRANSITORIO))
                .errorDefinitivo(repository.countByEstado(EstadoEnvioFacturacion.ERROR_DEFINITIVO))
                .prioritarios(repository.countByPrioridadGreaterThan(0))
                .pendienteMasAntiguo(repository
                        .findFirstByEstadoInOrderByFacturacionElectronicaIdAsc(PENDIENTES)
                        .map(mapper::toDomain)
                        .orElse(null))
                .proximoIntento(repository
                        .findFirstByEstadoInAndProximoIntentoIsNotNullOrderByProximoIntentoAsc(PENDIENTES)
                        .map(EnvioFacturacionEntity::getProximoIntento)
                        .orElse(null))
                .ultimoEnviadoAt(repository
                        .findFirstByEstadoOrderByEnviadoAtDesc(EstadoEnvioFacturacion.ENVIADA)
                        .map(EnvioFacturacionEntity::getEnviadoAt)
                        .orElse(null))
                .ultimoError(ultimosErrores.isEmpty() ? null : ultimosErrores.get(0))
                .ultimosErrores(ultimosErrores)
                .build();
    }

    private boolean esReclamable(EnvioFacturacionEntity entity, OffsetDateTime ahora) {
        if (entity.getEstado() == EstadoEnvioFacturacion.ENVIANDO) {
            return entity.getLeaseHasta() == null || !entity.getLeaseHasta().isAfter(ahora);
        }
        if (entity.getEstado() != EstadoEnvioFacturacion.PENDIENTE
                && entity.getEstado() != EstadoEnvioFacturacion.ERROR_TRANSITORIO) {
            return false;
        }
        return entity.getProximoIntento() == null || !entity.getProximoIntento().isAfter(ahora);
    }
}
