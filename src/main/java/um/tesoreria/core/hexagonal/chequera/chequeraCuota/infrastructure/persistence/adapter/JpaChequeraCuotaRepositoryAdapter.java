package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import um.tesoreria.core.audit.AuditBulkScope;
import um.tesoreria.core.audit.AuditBulkService;
import um.tesoreria.core.audit.AuditProperties;
import um.tesoreria.core.audit.BulkContext;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaInconsistencia;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.CuotaPeriodo;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaData;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.mapper.ChequeraCuotaMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository.JpaChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindAllTotalByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class JpaChequeraCuotaRepositoryAdapter implements ChequeraCuotaRepository {

    private final JpaChequeraCuotaRepository jpaChequeraCuotaRepository;
    private final ChequeraCuotaMapper mapper;
    private final ChequeraCuotaSerieEnricher serieEnricher;
    private final ChequeraCuotaReferenciaGateway referenciaGateway;
    private final ObjectProvider<FindPagosByChequeraUseCase> findPagosByChequeraUseCaseProvider;
    private final ObjectProvider<FindAllTotalByChequeraUseCase> findTotalsByChequeraUseCaseProvider;
    private final ObjectProvider<GetProductoByIdUseCase> getProductoByIdUseCaseProvider;
    private final AuditBulkService auditBulkService;
    private final AuditProperties auditProperties;

    @Override
    @Transactional(readOnly = true)
    public DeudaData findDeudaData(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        var cuotas = jpaChequeraCuotaRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId, (byte) 0, (byte) 0,
                        um.tesoreria.core.util.Tool.hourAbsoluteArgentina(), BigDecimal.ZERO)
                .stream()
                .map(mapper::toDomain)
                .toList();

        var pagos = findPagosByChequeraUseCaseProvider.getObject()
                .findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(pago -> DeudaData.DeudaPago.builder()
                        .cuotaKey(pago.getCuotaKey())
                        .importe(pago.getImporte())
                        .build())
                .toList();

        var totals = findTotalsByChequeraUseCaseProvider.getObject()
                .findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(total -> DeudaData.DeudaTotal.builder()
                        .total(total.getTotal())
                        .build())
                .toList();

        return DeudaData.builder()
                .cuotas(cuotas)
                .pagos(pagos)
                .totals(totals)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraCuota> findCuota1(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return jpaChequeraCuotaRepository
                .findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndCuotaIdOrderByProductoIdDesc(
                        facultadId, tipoChequeraId, chequeraSerieId, alternativaId, 1)
                .map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
                facultadId, tipoChequeraId, chequeraSerieId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllByChequeraAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        log.debug("\n\nProcessing JpaChequeraCuotaRepositoryAdapter.findAllByChequeraAlternativa\n\n");
        var cuotas = jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, Sort.by("vencimiento1").ascending()
                        .and(Sort.by("productoId").ascending().and(Sort.by("cuotaId").ascending()))
        );
        return toDomains(cuotas);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllByChequeraAlternativaConImporte(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndImporte1GreaterThan(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, (byte) 0, BigDecimal.ZERO,
                Sort.by("vencimiento1").ascending()
                        .and(Sort.by("productoId").ascending().and(Sort.by("cuotaId").ascending()))
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllByCuotasActivas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Byte baja) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndBaja(
                facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, baja
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllByCuotasPagadas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Byte pagado) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndPagado(
                facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, pagado
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllDebidas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, OffsetDateTime referencia) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, (byte) 0, (byte) 0, referencia, BigDecimal.ZERO
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllDebidasByFacultadAndLectivoAndGeografica(Integer facultadId, Integer lectivoId,
                                                                              Integer geograficaId,
                                                                              OffsetDateTime referencia) {
        var claves = referenciaGateway.findClavesByFacultadLectivoGeografica(facultadId, lectivoId, geograficaId);
        return toDomains(jpaChequeraCuotaRepository
                .findAllByFacultadIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, claves, (byte) 0, (byte) 0, referencia, BigDecimal.ZERO));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllDebidasByFacultadAndTipoChequeraAndLectivoAndGeografica(Integer facultadId,
                                                                                             Integer tipoChequeraId,
                                                                                             Integer lectivoId,
                                                                                             Integer geograficaId,
                                                                                             OffsetDateTime referencia) {
        var claves = referenciaGateway.findClavesByFacultadTipoLectivoGeografica(facultadId, tipoChequeraId,
                lectivoId, geograficaId);
        return toDomains(jpaChequeraCuotaRepository
                .findAllByFacultadIdAndTipoChequeraIdAndSeriesAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                        facultadId, tipoChequeraId, claves, (byte) 0, (byte) 0, referencia, BigDecimal.ZERO));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllDebidasByProducto(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Integer productoId, OffsetDateTime referencia) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndProductoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, productoId, (byte) 0, (byte) 0, referencia, BigDecimal.ZERO
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllPendientes(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndPagadoAndBajaAndCompensadaAndImporte1GreaterThan(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, (byte) 0, (byte) 0, (byte) 0, BigDecimal.ZERO
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllPendientesBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
        return toDomains(jpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndPagadoAndBaja(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, (byte) 0, (byte) 0
        ));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraCuota> findByChequeraCuotaId(Long chequeraCuotaId) {
        return jpaChequeraCuotaRepository.findByChequeraCuotaId(chequeraCuotaId).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraCuota> findByChequeraCuotaIdEscalar(Long chequeraCuotaId) {
        return jpaChequeraCuotaRepository.findByChequeraCuotaId(chequeraCuotaId).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllByIdEscalar(List<Long> chequeraCuotaIds) {
        if (chequeraCuotaIds == null || chequeraCuotaIds.isEmpty()) {
            return List.of();
        }
        return jpaChequeraCuotaRepository.findAllById(chequeraCuotaIds).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public Optional<ChequeraCuota> findByChequeraCuotaIdForUpdate(Long chequeraCuotaId) {
        return jpaChequeraCuotaRepository.findWithLockByChequeraCuotaId(chequeraCuotaId).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllPoliticaBySeries(Integer facultadId, Integer tipoChequeraId,
                                                       List<Long> chequeraSerieIds, Integer alternativaId) {
        if (chequeraSerieIds == null || chequeraSerieIds.isEmpty()) {
            return List.of();
        }
        return jpaChequeraCuotaRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdInAndAlternativaId(
                        facultadId, tipoChequeraId, chequeraSerieIds, alternativaId).stream()
                .map(this::toPoliticaDomain)
                .toList();
    }

    private ChequeraCuota toPoliticaDomain(
            um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository
                    .ChequeraCuotaPoliticaProjection projection) {
        return ChequeraCuota.builder()
                .chequeraCuotaId(projection.getChequeraCuotaId())
                .chequeraId(projection.getChequeraId())
                .facultadId(projection.getFacultadId())
                .tipoChequeraId(projection.getTipoChequeraId())
                .chequeraSerieId(projection.getChequeraSerieId())
                .productoId(projection.getProductoId())
                .alternativaId(projection.getAlternativaId())
                .cuotaId(projection.getCuotaId())
                .mes(projection.getMes())
                .anho(projection.getAnho())
                .arancelTipoId(projection.getArancelTipoId())
                .vencimiento1(projection.getVencimiento1())
                .importe1(projection.getImporte1())
                .importe1Original(projection.getImporte1Original())
                .vencimiento2(projection.getVencimiento2())
                .importe2(projection.getImporte2())
                .importe2Original(projection.getImporte2Original())
                .vencimiento3(projection.getVencimiento3())
                .importe3(projection.getImporte3())
                .importe3Original(projection.getImporte3Original())
                .codigoBarras(projection.getCodigoBarras())
                .i2Of5(projection.getI2Of5())
                .pagado(projection.getPagado())
                .baja(projection.getBaja())
                .manual(projection.getManual())
                .compensada(projection.getCompensada())
                .tramoId(projection.getTramoId())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraCuota> findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId) {
        return jpaChequeraCuotaRepository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId
        ).map(this::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraCuota> findOneActivaImpagaPrevia(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, OffsetDateTime referencia) {
        return jpaChequeraCuotaRepository.findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndPagadoAndImporte1GreaterThanAndVencimiento1LessThanOrderByVencimiento1Desc(
                facultadId, tipoChequeraId, chequeraSerieId, alternativaId, (byte) 0, (byte) 0, BigDecimal.ZERO, referencia
        ).map(this::toDomain);
    }

    @Override
    public List<ChequeraCuota> saveAll(List<ChequeraCuota> chequeraCuotas) {
        // Una generación masiva se audita como SUMMARY/BULK (conteos por entidad) para no
        // llenar el outbox con miles de filas; por debajo del umbral se audita fila por fila.
        if (chequeraCuotas.size() < auditProperties.getBulkMinRows()
                || !TransactionSynchronizationManager.isSynchronizationActive()) {
            return chequeraCuotas.stream().map(this::save).toList();
        }
        try (AuditBulkScope ignored = auditBulkService.begin(
                BulkContext.of("alta-cuotas", null, null, null))) {
            return chequeraCuotas.stream().map(this::save).toList();
        }
    }

    @Override
    public ChequeraCuota save(ChequeraCuota chequeraCuota) {
        if (chequeraCuota.getChequeraCuotaId() != null) {
            var existingOpt = jpaChequeraCuotaRepository.findByChequeraCuotaId(chequeraCuota.getChequeraCuotaId());
            if (existingOpt.isPresent()) {
                ChequeraCuotaEntity entity = existingOpt.get();
                mapper.updateEntity(chequeraCuota, entity);
                return mapper.toDomain(jpaChequeraCuotaRepository.save(entity));
            }
        }
        ChequeraCuotaEntity entity = mapper.toEntity(chequeraCuota);
        return mapper.toDomain(jpaChequeraCuotaRepository.save(entity));
    }

    @Override
    public void deleteAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        jpaChequeraCuotaRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuotaPeriodo> findCuotaPeriodosByLectivoId(Integer lectivoId) {
        return jpaChequeraCuotaRepository.findCuotaPeriodosByClaves(
                referenciaGateway.findClavesByLectivo(lectivoId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuotaDeudaPersona> findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds) {
        return enrichProductos(jpaChequeraCuotaRepository
                .findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                        facultadId, tipoChequeraId, chequeraSerieIds));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta) {
        return toDomains(jpaChequeraCuotaRepository.findAllByVencimiento1Between(desde, hasta));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuotaInconsistencia> findAllInconsistenciasResumen(OffsetDateTime desde, OffsetDateTime hasta) {
        return jpaChequeraCuotaRepository.findResumenByVencimiento1Between(desde, hasta)
                .stream()
                .map(proyeccion -> new ChequeraCuotaInconsistencia(
                        proyeccion.getChequeraCuotaId(), proyeccion.getChequeraId(),
                        proyeccion.getFacultadId(), proyeccion.getTipoChequeraId(),
                        proyeccion.getChequeraSerieId(), proyeccion.getProductoId(),
                        proyeccion.getAlternativaId(), proyeccion.getCuotaId(),
                        proyeccion.getMes(), proyeccion.getAnho(),
                        proyeccion.getVencimiento1(), proyeccion.getVencimiento2(),
                        proyeccion.getVencimiento3(), proyeccion.getImporte1(),
                        proyeccion.getImporte2(), proyeccion.getImporte3(),
                        proyeccion.getImporte1Original(), proyeccion.getImporte2Original(),
                        proyeccion.getImporte3Original(), proyeccion.getCodigoBarras()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraCuota> findAllById(List<Long> chequeraCuotaIds) {
        if (chequeraCuotaIds == null || chequeraCuotaIds.isEmpty()) {
            return List.of();
        }
        return toDomains(jpaChequeraCuotaRepository.findAllById(chequeraCuotaIds));
    }

    private List<ChequeraCuota> toDomains(List<ChequeraCuotaEntity> entities) {
        return serieEnricher.enrich(entities.stream().map(mapper::toDomain).toList());
    }

    private ChequeraCuota toDomain(ChequeraCuotaEntity entity) {
        return serieEnricher.enrich(mapper.toDomain(entity));
    }

    private List<ChequeraCuotaDeudaPersona> enrichProductos(List<ChequeraCuotaDeudaPersona> filas) {
        if (filas == null || filas.isEmpty()) {
            return filas;
        }
        GetProductoByIdUseCase getProductoByIdUseCase = getProductoByIdUseCaseProvider.getObject();
        Map<Integer, Optional<String>> cache = new HashMap<>();
        for (ChequeraCuotaDeudaPersona fila : filas) {
            if (fila.getProductoId() != null) {
                String nombre = cache.computeIfAbsent(fila.getProductoId(),
                        id -> getProductoByIdUseCase.getProductoById(id).map(p -> p.getNombre())).orElse(null);
                fila.setProductoNombre(nombre);
            }
        }
        return filas;
    }
}
