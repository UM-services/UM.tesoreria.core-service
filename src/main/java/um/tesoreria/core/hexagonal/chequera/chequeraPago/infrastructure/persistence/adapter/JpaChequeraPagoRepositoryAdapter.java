package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.out.ChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.mapper.ChequeraPagoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository.JpaChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraPagoRepositoryAdapter implements ChequeraPagoRepository {

    private final JpaChequeraPagoRepository jpaChequeraPagoRepository;
    private final ChequeraPagoMapper chequeraPagoMapper;
    private final ChequeraCuotaService chequeraCuotaService;

    @Override
    public List<ChequeraPago> findAllByTipoPagoAndAcreditacion(Integer tipoPagoId, OffsetDateTime fechaAcreditacion) {
        return jpaChequeraPagoRepository.findAllByTipoPagoIdAndAcreditacion(tipoPagoId, fechaAcreditacion).stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChequeraPago> findAllByTipoPagoAndFechaGreaterThanEqualAndFechaLessThan(Integer tipoPagoId,
                                                                                       OffsetDateTime fechaInicio,
                                                                                       OffsetDateTime fechaFin) {
        return jpaChequeraPagoRepository
                .findAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(tipoPagoId, fechaInicio, fechaFin).stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChequeraPago> findAllByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        List<ChequeraPagoEntity> pagos = jpaChequeraPagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
        pagos.forEach(this::fillChequeraCuotaId);
        return jpaChequeraPagoRepository.saveAll(pagos).stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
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
    public List<ChequeraPago> findAllByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer productoId, Integer alternativaId, Integer cuotaId) {
        List<ChequeraPagoEntity> pagos = jpaChequeraPagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId);
        pagos.forEach(this::fillChequeraCuotaId);
        return jpaChequeraPagoRepository.saveAll(pagos).stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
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

        return validPagos.stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChequeraPago> findAllByFacultadAndTipoChequeraAndLectivo(Integer facultadId, Integer tipoChequeraId, Integer lectivoId) {
        return jpaChequeraPagoRepository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoId(facultadId, tipoChequeraId, lectivoId)
                .stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                                   Integer geograficaId) {
        List<ChequeraPagoEntity> pagos = geograficaId == null || geograficaId <= 0
                ? jpaChequeraPagoRepository
                        .findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoId(facultadId,
                                tipoChequeraId, lectivoId)
                : jpaChequeraPagoRepository
                        .findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoIdAndChequeraCuotaChequeraSerieGeograficaId(
                                facultadId, tipoChequeraId, lectivoId, geograficaId);
        return pagos.stream().map(this::toPlanilla).toList();
    }

    private ChequeraPagoPlanilla toPlanilla(ChequeraPagoEntity pago) {
        var cuota = pago.getChequeraCuota();
        var serie = cuota == null ? null : cuota.getChequeraSerie();
        var persona = serie == null ? null : serie.getPersona();
        var domicilio = serie == null ? null : serie.getDomicilio();
        return ChequeraPagoPlanilla.builder()
                .chequeraPagoId(pago.getChequeraPagoId())
                .facultadId(pago.getFacultadId())
                .facultadNombre(cuota != null && cuota.getFacultad() != null ? cuota.getFacultad().getNombre() : "")
                .tipoChequeraId(pago.getTipoChequeraId())
                .tipoChequeraNombre(cuota != null && cuota.getTipoChequera() != null
                        ? cuota.getTipoChequera().getNombre() : "")
                .chequeraSerieId(pago.getChequeraSerieId())
                .lectivoId(serie == null ? null : serie.getLectivoId())
                .lectivoNombre(serie != null && serie.getLectivo() != null ? serie.getLectivo().getNombre() : "")
                .geograficaId(serie == null ? null : serie.getGeograficaId())
                .geograficaNombre(serie != null && serie.getGeografica() != null
                        ? serie.getGeografica().getNombre() : "")
                .personaId(serie == null ? null : serie.getPersonaId())
                .documentoId(serie == null ? null : serie.getDocumentoId())
                .apellido(persona == null ? "" : persona.getApellido())
                .nombre(persona == null ? "" : persona.getNombre())
                .mes(pago.getMes())
                .anho(pago.getAnho())
                .fecha(pago.getFecha())
                .importe(pago.getImporte())
                .tipoPagoNombre(pago.getTipoPago() == null ? "" : pago.getTipoPago().getNombre())
                .emailInstitucional(domicilio == null ? "" : domicilio.getEmailInstitucional())
                .emailPersonal(domicilio == null ? "" : domicilio.getEmailPersonal())
                .build();
    }

    @Override
    public Optional<ChequeraPago> findByChequeraPagoId(Long chequeraPagoId) {
        return jpaChequeraPagoRepository.findByChequeraPagoId(chequeraPagoId)
                .map(entity -> {
                    if (entity.getChequeraCuotaId() == null) {
                        fillChequeraCuotaId(entity);
                        return jpaChequeraPagoRepository.save(entity);
                    }
                    return entity;
                })
                .map(chequeraPagoMapper::toDomain);
    }

    @Override
    public Optional<ChequeraPago> findByIdMercadoPago(String idMercadoPago) {
        return jpaChequeraPagoRepository.findByIdMercadoPago(idMercadoPago)
                .map(chequeraPagoMapper::toDomain);
    }

    @Override
    public Optional<ChequeraPago> findTopByCompositeKeyOrderByOrdenDesc(Integer facultadId, Integer tipoChequeraId,
                                                                         Long chequeraSerieId, Integer productoId,
                                                                         Integer alternativaId, Integer cuotaId) {
        return jpaChequeraPagoRepository
                .findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdOrderByOrdenDesc(
                        facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId, cuotaId)
                .map(chequeraPagoMapper::toDomain);
    }

    @Override
    public List<ChequeraPago> findAllByArchivo(String archivo) {
        return jpaChequeraPagoRepository.findAllByArchivo(archivo).stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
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
    public ChequeraPago save(ChequeraPago chequeraPago) {
        ChequeraPagoEntity entity = chequeraPagoMapper.toEntity(chequeraPago);
        fillChequeraCuotaId(entity);
        ChequeraPagoEntity saved = jpaChequeraPagoRepository.save(entity);
        return chequeraPagoMapper.toDomain(saved);
    }

    @Override
    public List<ChequeraPago> saveAll(List<ChequeraPago> chequeraPagos) {
        List<ChequeraPagoEntity> entities = chequeraPagos.stream()
                .map(chequeraPagoMapper::toEntity)
                .collect(Collectors.toList());
        entities.forEach(this::fillChequeraCuotaId);
        return jpaChequeraPagoRepository.saveAll(entities).stream()
                .map(chequeraPagoMapper::toDomain)
                .collect(Collectors.toList());
    }

    private boolean fillChequeraCuotaId(ChequeraPagoEntity pago) {
        if (pago.getChequeraCuotaId() == null) {
            pago.setChequeraCuotaId(chequeraCuotaService.findByUnique(
                    pago.getFacultadId(),
                    pago.getTipoChequeraId(),
                    pago.getChequeraSerieId(),
                    pago.getProductoId(),
                    pago.getAlternativaId(),
                    pago.getCuotaId()
            ).getChequeraCuotaId());
            return true;
        }
        return false;
    }

    private boolean isValidChequeraPago(ChequeraPagoEntity pago) {
        return Optional.ofNullable(pago.getChequeraCuota())
                .map(ChequeraCuotaEntity::getChequeraSerie)
                .map(ChequeraSerieEntity::getPersona)
                .isPresent();
    }

}
