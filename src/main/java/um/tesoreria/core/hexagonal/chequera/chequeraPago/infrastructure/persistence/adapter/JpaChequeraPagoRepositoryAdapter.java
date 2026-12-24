package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoProducto;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoTipoPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoReferenciaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.mapper.ChequeraPagoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository.JpaChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByFacultadUseCase;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraPagoRepositoryAdapter implements ChequeraPagoRepository {

    private final JpaChequeraPagoRepository jpaChequeraPagoRepository;
    private final ChequeraPagoMapper chequeraPagoMapper;
    private final ChequeraPagoReferenciaGateway chequeraPagoReferenciaGateway;
    private final GetChequeraSerieByFacultadUseCase getChequeraSerieByFacultadUseCase;

    @Autowired(required = false)
    private ChequeraPagoPlanillaEnricher planillaEnricher;

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraPago> findAllByTipoPagoAndAcreditacion(Integer tipoPagoId, OffsetDateTime fechaAcreditacion) {
        return mapEntities(jpaChequeraPagoRepository
                .findAllByTipoPagoIdAndAcreditacion(tipoPagoId, fechaAcreditacion));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraPago> findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(Integer tipoPagoId,
                                                                                       OffsetDateTime fechaInicio,
                                                                                       OffsetDateTime fechaFin) {
        return mapEntities(jpaChequeraPagoRepository
                .findAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(tipoPagoId, fechaInicio, fechaFin));
    }

    @Override
    @Transactional
    public List<ChequeraPago> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        List<ChequeraPagoEntity> pagos = jpaChequeraPagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
        pagos.forEach(this::fillChequeraCuotaId);
        return mapEntities(jpaChequeraPagoRepository.saveAll(pagos));
    }

    @Override
    public Set<String> findCuotaKeysBySeries(Integer facultadId, Integer tipoChequeraId,
                                             List<Long> chequeraSerieIds) {
        if (chequeraSerieIds == null || chequeraSerieIds.isEmpty()) {
            return Set.of();
        }
        return jpaChequeraPagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn(
                        facultadId, tipoChequeraId, chequeraSerieIds).stream()
                .map(pago -> pago.getFacultadId() + "." + pago.getTipoChequeraId() + "."
                        + pago.getChequeraSerieId() + "." + pago.getProductoId() + "."
                        + pago.getAlternativaId() + "." + pago.getCuotaId())
                .collect(Collectors.toSet());
    }

    @Override
    public boolean existsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return jpaChequeraPagoRepository.existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId,
                tipoChequeraId, chequeraSerieId);
    }

    @Override
    @Transactional
    public List<ChequeraPago> findAllByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer productoId, Integer alternativaId, Integer cuotaId) {
        List<ChequeraPagoEntity> pagos = jpaChequeraPagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
        pagos.forEach(this::fillChequeraCuotaId);
        return mapEntities(jpaChequeraPagoRepository.saveAll(pagos));
    }

    @Override
    @Transactional
    public List<ChequeraPago> findPendientesFactura(OffsetDateTime fechaInicio, OffsetDateTime fechaFin, Integer tipoPagoThreshold) {
        List<ChequeraPagoEntity> pagos = jpaChequeraPagoRepository
                .findAllByFechaGreaterThanEqualAndFechaLessThanAndTipoPagoIdGreaterThan(
                        fechaInicio, fechaFin, tipoPagoThreshold);

        // Sólo se persisten las filas legacy a las que les faltaba el vínculo con la cuota.
        // Antes se hacía saveAll(pagos) sobre todo el resultado, lo que re-mergeaba cada pago
        // del período en cada corrida sin escribir nada.
        List<ChequeraPagoEntity> rellenados = new ArrayList<>();
        for (ChequeraPagoEntity pago : pagos) {
            if (fillChequeraCuotaId(pago)) {
                rellenados.add(pago);
            }
        }
        if (!rellenados.isEmpty()) {
            jpaChequeraPagoRepository.saveAll(rellenados);
        }

        List<ChequeraPagoEntity> validPagos = pagos.stream()
                .filter(this::isValidChequeraPago)
                .collect(Collectors.toList());

        return mapEntities(validPagos);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraPago> findAllByFacultadAndTipoChequeraAndLectivo(Integer facultadId, Integer tipoChequeraId, Integer lectivoId) {
        List<Long> chequeraSerieIds = getChequeraSerieByFacultadUseCase
                .getAllByFacultadAndLectivoAndTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .map(serie -> serie.getChequeraSerieId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (chequeraSerieIds.isEmpty()) {
            return List.of();
        }
        return mapEntities(jpaChequeraPagoRepository
                .findWithGraphByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn(facultadId, tipoChequeraId, chequeraSerieIds));
    }

    @Override
    public List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                                   Integer geograficaId) {
        List<Long> chequeraSerieIds = getChequeraSerieByFacultadUseCase
                .getAllByFacultadAndLectivoAndTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .filter(serie -> geograficaId == null || geograficaId <= 0
                        || Objects.equals(serie.getGeograficaId(), geograficaId))
                .map(serie -> serie.getChequeraSerieId())
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (chequeraSerieIds.isEmpty()) {
            return List.of();
        }
        var filas = jpaChequeraPagoRepository.findPlanilla(facultadId, tipoChequeraId, chequeraSerieIds);
        return planillaEnricher == null ? filas : planillaEnricher.enrich(filas);
    }

    @Override
    @Transactional
    public Optional<ChequeraPago> findByChequeraPagoId(Long chequeraPagoId) {
        return jpaChequeraPagoRepository.findByChequeraPagoId(chequeraPagoId)
                .map(entity -> {
                    if (entity.getChequeraCuotaId() == null) {
                        fillChequeraCuotaId(entity);
                        entity = jpaChequeraPagoRepository.save(entity);
                    }
                    return enrichCuota(mapEntity(entity, chequeraPagoReferenciaGateway.findAllTiposPago(),
                            chequeraPagoReferenciaGateway.findAllProductos(),
                            chequeraPagoReferenciaGateway.findCuotasEscalaresByIds(
                                    entity.getChequeraCuotaId() == null ? List.of() : List.of(entity.getChequeraCuotaId()))));
                });
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraPago> findByIdMercadoPago(String idMercadoPago) {
        return jpaChequeraPagoRepository.findByIdMercadoPago(idMercadoPago)
                .map(entity -> enrichCuota(mapEntity(entity, chequeraPagoReferenciaGateway.findAllTiposPago(),
                        chequeraPagoReferenciaGateway.findAllProductos(),
                        chequeraPagoReferenciaGateway.findCuotasEscalaresByIds(
                                entity.getChequeraCuotaId() == null ? List.of() : List.of(entity.getChequeraCuotaId())))));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChequeraPago> findTopByCompositeKeyOrderByOrdenDesc(Integer facultadId, Integer tipoChequeraId,
                                                                         Long chequeraSerieId, Integer productoId,
                                                                         Integer alternativaId, Integer cuotaId) {
        return jpaChequeraPagoRepository
                .findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdOrderByOrdenDesc(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId)
                .map(chequeraPagoMapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChequeraPago> findAllByArchivo(String archivo) {
        return mapEntities(jpaChequeraPagoRepository.findAllByArchivo(archivo));
    }

    @Override
    public void deleteAllByArchivo(String archivo) {
        jpaChequeraPagoRepository.deleteAllByArchivo(archivo);
    }

    @Override
    public void deleteById(Long chequeraPagoId) {
        jpaChequeraPagoRepository.deleteById(chequeraPagoId);
    }

    @Override
    public void deleteAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        jpaChequeraPagoRepository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    @Transactional
    public ChequeraPago save(ChequeraPago chequeraPago) {
        ChequeraPagoEntity entity = chequeraPagoMapper.toEntity(chequeraPago);
        fillChequeraCuotaId(entity);
        ChequeraPagoEntity saved = jpaChequeraPagoRepository.save(entity);
        return chequeraPagoMapper.toDomain(saved);
    }

    @Override
    @Transactional
    public List<ChequeraPago> saveAll(List<ChequeraPago> chequeraPagos) {
        List<ChequeraPagoEntity> entities = chequeraPagos.stream()
                .map(chequeraPagoMapper::toEntity)
                .collect(Collectors.toList());
        entities.forEach(this::fillChequeraCuotaId);
        return jpaChequeraPagoRepository.saveAll(entities).stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
    }

    private List<ChequeraPago> mapEntities(List<ChequeraPagoEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        Map<Integer, ChequeraPagoTipoPago> tiposPago = chequeraPagoReferenciaGateway.findAllTiposPago();
        Map<Integer, ChequeraPagoProducto> productos = chequeraPagoReferenciaGateway.findAllProductos();
        List<Long> cuotaIds = entities.stream()
                .map(ChequeraPagoEntity::getChequeraCuotaId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<Long, ChequeraPagoCuota> cuotas = chequeraPagoReferenciaGateway.findCuotasEscalaresByIds(cuotaIds);
        return entities.stream()
                .map(entity -> mapEntity(entity, tiposPago, productos, cuotas))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private ChequeraPago mapEntity(ChequeraPagoEntity entity, Map<Integer, ChequeraPagoTipoPago> tiposPago,
                                   Map<Integer, ChequeraPagoProducto> productos,
                                   Map<Long, ChequeraPagoCuota> cuotas) {
        ChequeraPago pago = chequeraPagoMapper.toDomain(entity);
        if (pago == null) {
            return null;
        }
        if (pago.getTipoPagoId() != null) {
            pago.setTipoPago(tiposPago.get(pago.getTipoPagoId()));
        }
        if (pago.getProductoId() != null) {
            pago.setProducto(productos.get(pago.getProductoId()));
        }
        if (pago.getChequeraCuotaId() != null) {
            pago.setChequeraCuota(cuotas.get(pago.getChequeraCuotaId()));
        }
        return pago;
    }

    private boolean fillChequeraCuotaId(ChequeraPagoEntity pago) {
        if (pago.getChequeraCuotaId() == null) {
            ChequeraPagoCuota cuota = chequeraPagoReferenciaGateway.findCuotaByUnique(
                    pago.getFacultadId(),
                    pago.getTipoChequeraId(),
                    pago.getChequeraSerieId(),
                    pago.getProductoId(),
                    pago.getAlternativaId(),
                    pago.getCuotaId()
            ).orElseThrow(() -> new IllegalStateException(
                    "Cannot find ChequeraCuota " + pago.getFacultadId() + "/" + pago.getTipoChequeraId() + "/"
                            + pago.getChequeraSerieId() + "/" + pago.getProductoId() + "/"
                            + pago.getAlternativaId() + "/" + pago.getCuotaId()));
            pago.setChequeraCuotaId(cuota.getChequeraCuotaId());
            return true;
        }
        return false;
    }

    private ChequeraPago enrichCuota(ChequeraPago pago) {
        if (pago == null || pago.getChequeraCuota() == null || pago.getChequeraCuota().getChequeraCuotaId() == null) {
            return pago;
        }
        try {
            chequeraPagoReferenciaGateway
                    .findCuotaEnriquecidaById(pago.getChequeraCuota().getChequeraCuotaId())
                    .ifPresent(pago::setChequeraCuota);
        } catch (RuntimeException ignored) {
            // La cuota referenciada puede haber sido eliminada; se conserva el pago con la cuota mapeada.
        }
        return pago;
    }

    private boolean isValidChequeraPago(ChequeraPagoEntity pago) {
        if (pago.getChequeraCuotaId() == null) {
            return false;
        }
        try {
            var cuota = chequeraPagoReferenciaGateway
                    .findCuotaEnriquecidaById(pago.getChequeraCuotaId()).orElse(null);
            if (cuota == null) {
                return false;
            }
            var serie = cuota.getChequeraSerie();
            return serie != null && serie.getPersonaId() != null && serie.getDocumentoId() != null;
        } catch (RuntimeException e) {
            return false;
        }
    }

}
