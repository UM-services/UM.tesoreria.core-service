package um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ArancelTipoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.CarreraData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraEliminadaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraSerieData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DebitoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.DomicilioData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.EnvioSolicitudCreacionData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.FacultadData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.GeograficaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.LectivoAlternativaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.LectivoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.LegajoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.MercadoPagoContextData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.PersonaData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.TipoChequeraData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.out.ChequeraGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.DeleteAllChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.DeleteAllByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllByChequeraAlternativaConImporteUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllByChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllDebidasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ChequeraPagoAsientoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.DeletePagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraSerieControlUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.DeleteChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieSpecialQueriesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.SpoterDataUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.UpdateChequeraSerieUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.DeleteChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.CreateChequeraEliminadaUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.GetChequeraEliminadaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.UpdateDomicilioUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByFechaUseCase;
import um.tesoreria.core.hexagonal.chequera.producto.domain.ports.in.GetProductoByIdUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.FindActiveByChequeraCuotaIdUseCase;
import um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in.ChequeraDebitoUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.FindLegajoByUniqueUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByUniqueUseCase;
import um.tesoreria.core.hexagonal.academico.curso.domain.ports.in.GetTopCursoByClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.ports.in.GetCarreraChequeraByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.EnvioSolicitudUseCase;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.TrackChequeraImpresionUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraGatewayAdapter implements ChequeraGateway {

    private static final JsonMapper MAPPER = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .findAndAddModules()
            .build();

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;
    private final GetChequeraSerieSpecialQueriesUseCase getChequeraSerieSpecialQueriesUseCase;
    private final GetChequeraSerieByPersonaUseCase getChequeraSerieByPersonaUseCase;
    private final UpdateChequeraSerieUseCase updateChequeraSerieUseCase;
    private final DeleteChequeraSerieUseCase deleteChequeraSerieUseCase;
    private final FindAllByChequeraAlternativaUseCase findAllByChequeraAlternativaUseCase;
    private final FindAllByChequeraAlternativaConImporteUseCase findAllByChequeraAlternativaConImporteUseCase;
    private final FindAllDebidasUseCase findAllDebidasUseCase;
    private final GetChequeraCuotaByUniqueUseCase getChequeraCuotaByUniqueUseCase;
    private final DeleteAllByChequeraUseCase deleteAllByChequeraUseCase;
    private final FindPagosByChequeraUseCase findPagosByChequeraUseCase;
    private final DeletePagosByChequeraUseCase deletePagosByChequeraUseCase;
    private final ChequeraPagoAsientoUseCase chequeraPagoAsientoUseCase;
    private final DeleteAllChequeraAlternativaUseCase deleteAllChequeraAlternativaUseCase;
    private final DeleteChequeraTotalUseCase deleteChequeraTotalUseCase;
    private final ChequeraSerieControlUseCase chequeraSerieControlUseCase;
    private final GetChequeraEliminadaByUniqueUseCase getChequeraEliminadaByUniqueUseCase;
    private final CreateChequeraEliminadaUseCase createChequeraEliminadaUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final GetPersonaByIdUseCase getPersonaByIdUseCase;
    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    private final UpdateDomicilioUseCase updateDomicilioUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetLectivoByFechaUseCase getLectivoByFechaUseCase;
    private final GetArancelTipoByIdUseCase getArancelTipoByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetProductoByIdUseCase getProductoByIdUseCase;
    private final FindActiveByChequeraCuotaIdUseCase findActiveByChequeraCuotaIdUseCase;
    private final ChequeraDebitoUseCase chequeraDebitoUseCase;
    private final SpoterDataUseCase spoterDataUseCase;
    private final FindLegajoByUniqueUseCase findLegajoByUniqueUseCase;
    private final GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase getCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase;
    private final GetLectivoAlternativaByUniqueUseCase getLectivoAlternativaByUniqueUseCase;
    private final GetTopCursoByClaseChequeraUseCase getTopCursoByClaseChequeraUseCase;
    private final GetCarreraChequeraByUniqueUseCase getCarreraChequeraByUniqueUseCase;
    private final EnvioSolicitudUseCase envioSolicitudUseCase;
    private final TrackChequeraImpresionUseCase trackChequeraImpresionUseCase;

    private static ChequeraSerieData toSerieData(Object source) {
        return MAPPER.convertValue(source, ChequeraSerieData.class);
    }

    private static ChequeraCuotaData toCuotaData(Object source) {
        return MAPPER.convertValue(source, ChequeraCuotaData.class);
    }

    private static ChequeraPagoData toPagoData(Object source) {
        return MAPPER.convertValue(source, ChequeraPagoData.class);
    }

    @Override
    public ChequeraSerieData findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        var serie = getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));
        return toSerieData(serie);
    }

    @Override
    public ChequeraSerieData findSerieByChequeraId(Long chequeraId) {
        var serie = getChequeraSerieByIdUseCase.getById(chequeraId)
                .orElseThrow(() -> new IllegalStateException("Cannot find ChequeraSerie " + chequeraId));
        return toSerieData(serie);
    }

    @Override
    public Optional<ChequeraSerieData> findLastPreuniversitario(BigDecimal personaId, Integer documentoId,
                                                                Integer facultadId) {
        return getChequeraSerieSpecialQueriesUseCase
                .findLastPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadId(personaId, documentoId, facultadId)
                .map(ChequeraGatewayAdapter::toSerieData);
    }

    @Override
    public List<ChequeraSerieData> findSeriesByPersonaFacultadLectivo(BigDecimal personaId, Integer documentoId,
                                                                      Integer facultadId, Integer lectivoId) {
        return getChequeraSerieByPersonaUseCase
                .getAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(personaId, documentoId, facultadId,
                        lectivoId).stream().map(ChequeraGatewayAdapter::toSerieData).toList();
    }

    @Override
    public void updateSerieAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                       Integer alternativaId) {
        var serie = getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));
        serie.setAlternativaId(alternativaId);
        updateChequeraSerieUseCase.update(serie, serie.getChequeraId());
    }

    @Override
    public void deleteSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        deleteChequeraSerieUseCase.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public List<ChequeraCuotaData> findCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer alternativaId) {
        return findAllByChequeraAlternativaUseCase
                .findAllByChequeraAlternativa(facultadId, tipoChequeraId, chequeraSerieId, alternativaId).stream()
                .map(ChequeraGatewayAdapter::toCuotaData).toList();
    }

    @Override
    public List<ChequeraCuotaData> findCuotasConImporte(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId, Integer alternativaId) {
        return findAllByChequeraAlternativaConImporteUseCase
                .findAllByChequeraAlternativaConImporte(facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .stream().map(ChequeraGatewayAdapter::toCuotaData).toList();
    }

    @Override
    public List<ChequeraCuotaData> findCuotasDebidas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer alternativaId, OffsetDateTime referencia) {
        return findAllDebidasUseCase.findAllDebidas(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                referencia).stream().map(ChequeraGatewayAdapter::toCuotaData).toList();
    }

    @Override
    public ChequeraCuotaData findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                               Integer productoId, Integer alternativaId, Integer cuotaId) {
        var cuota = getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId, cuotaId)
                .orElseThrow(() -> new IllegalStateException("Cannot find ChequeraCuota"));
        return toCuotaData(cuota);
    }

    @Override
    public void deleteCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        deleteAllByChequeraUseCase.deleteAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public List<ChequeraPagoData> findPagosByChequera(Integer facultadId, Integer tipoChequeraId,
                                                      Long chequeraSerieId) {
        return findPagosByChequeraUseCase.findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(ChequeraGatewayAdapter::toPagoData).toList();
    }

    @Override
    public void deletePagosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        deletePagosByChequeraUseCase.deletePagosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void deleteAsientosByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        chequeraPagoAsientoUseCase.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
                chequeraSerieId);
    }

    @Override
    public void deleteAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        deleteAllChequeraAlternativaUseCase.deleteAllChequeraAlternativa(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void deleteTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        deleteChequeraTotalUseCase.deleteAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void markControlEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        chequeraSerieControlUseCase.markEliminada(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public boolean existsEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraEliminadaByUniqueUseCase.findByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .isPresent();
    }

    @Override
    public void registerEliminada(ChequeraEliminadaData data) {
        createChequeraEliminadaUseCase.createChequeraEliminada(data.getFacultadId(), data.getTipoChequeraId(),
                data.getChequeraSerieId(), data.getPersonaId(), data.getDocumentoId(), data.getLectivoId(),
                data.getArancelTipoId(), data.getCursoId(), data.getAsentado(), data.getGeograficaId(),
                data.getFecha(), data.getCuotasPagadas(), data.getObservaciones(), data.getAlternativaId(),
                data.getAlgoPagado(), data.getTipoImpresionId(), data.getUsuarioId());
    }

    @Override
    public FacultadData findFacultad(Integer facultadId) {
        var facultad = getFacultadByIdUseCase.getById(facultadId)
                .orElseThrow(() -> new IllegalStateException("Cannot find Facultad " + facultadId));
        return MAPPER.convertValue(facultad, FacultadData.class);
    }

    @Override
    public Optional<FacultadData> findFacultadOptional(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> MAPPER.convertValue(facultad, FacultadData.class));
    }

    @Override
    public TipoChequeraData findTipoChequera(Integer tipoChequeraId) {
        var tipoChequera = getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId)
                .orElseThrow(() -> new IllegalStateException("Cannot find TipoChequera " + tipoChequeraId));
        return MAPPER.convertValue(tipoChequera, TipoChequeraData.class);
    }

    @Override
    public PersonaData findPersona(BigDecimal personaId, Integer documentoId) {
        return MAPPER.convertValue(getPersonaByUniqueUseCase.findByUnique(personaId, documentoId), PersonaData.class);
    }

    @Override
    public Optional<PersonaData> findPersonaOptional(BigDecimal personaId, Integer documentoId) {
        try {
            return Optional.of(MAPPER.convertValue(getPersonaByUniqueUseCase.findByUnique(personaId, documentoId),
                    PersonaData.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public PersonaData findPersonaById(BigDecimal personaId) {
        return MAPPER.convertValue(getPersonaByIdUseCase.findByPersonaId(personaId), PersonaData.class);
    }

    @Override
    public Optional<DomicilioData> findDomicilio(BigDecimal personaId, Integer documentoId) {
        try {
            return Optional.of(MAPPER.convertValue(getDomicilioByUniqueUseCase.getDomicilioByUnique(personaId,
                    documentoId), DomicilioData.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<DomicilioData> updateEmailInstitucional(BigDecimal personaId, Integer documentoId,
                                                            String email) {
        try {
            var domicilio = getDomicilioByUniqueUseCase.getDomicilioByUnique(personaId, documentoId);
            domicilio.setEmailInstitucional(email);
            return updateDomicilioUseCase.updateDomicilio(domicilio.getDomicilioId(), domicilio)
                    .map(d -> MAPPER.convertValue(d, DomicilioData.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public LectivoData findLectivo(Integer lectivoId) {
        var lectivo = getLectivoByIdUseCase.getLectivoById(lectivoId)
                .orElseThrow(() -> new IllegalStateException("Cannot find Lectivo " + lectivoId));
        return MAPPER.convertValue(lectivo, LectivoData.class);
    }

    @Override
    public Optional<LectivoData> findLectivoOptional(Integer lectivoId) {
        return getLectivoByIdUseCase.getLectivoById(lectivoId)
                .map(lectivo -> MAPPER.convertValue(lectivo, LectivoData.class));
    }

    @Override
    public LectivoData findLectivoByFecha(OffsetDateTime fecha) {
        var lectivo = getLectivoByFechaUseCase.getLectivoByFecha(fecha)
                .orElseThrow(() -> new IllegalStateException("Cannot find Lectivo at " + fecha));
        return MAPPER.convertValue(lectivo, LectivoData.class);
    }

    @Override
    public Optional<ArancelTipoData> findArancelTipo(Integer arancelTipoId) {
        return getArancelTipoByIdUseCase.getArancelTipoById(arancelTipoId)
                .map(a -> MAPPER.convertValue(a, ArancelTipoData.class));
    }

    @Override
    public Optional<GeograficaData> findGeografica(Integer geograficaId) {
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId)
                .map(g -> MAPPER.convertValue(g, GeograficaData.class));
    }

    @Override
    public String findProductoNombre(Integer productoId) {
        return getProductoByIdUseCase.getProductoById(productoId)
                .map(producto -> producto.getNombre()).orElse("");
    }

    @Override
    public Optional<MercadoPagoContextData> findActiveContext(Long chequeraCuotaId) {
        try {
            var context = findActiveByChequeraCuotaIdUseCase.findActiveByChequeraCuotaId(chequeraCuotaId);
            return Optional.of(MAPPER.convertValue(context, MercadoPagoContextData.class));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<DebitoData> findLastDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                               Integer alternativaId) {
        return chequeraDebitoUseCase
                .findOptionalLastByChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .map(debito -> MAPPER.convertValue(debito, DebitoData.class));
    }

    @Override
    public List<DebitoData> findDebitosByAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer alternativaId, Integer debitoTipoId) {
        return chequeraDebitoUseCase.findAllByAlternativa(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                debitoTipoId).stream().map(debito -> MAPPER.convertValue(debito, DebitoData.class)).toList();
    }

    @Override
    public void addDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Long chequeraId,
                          Integer productoId, Integer alternativaId, Integer cuotaId, OffsetDateTime fechaVencimiento,
                          Integer debitoTipoId, String cbu, String numeroTarjeta, String observaciones) {
        chequeraDebitoUseCase.addDebito(facultadId, tipoChequeraId, chequeraSerieId, chequeraId, productoId,
                alternativaId, cuotaId, fechaVencimiento, debitoTipoId, cbu, numeroTarjeta, observaciones);
    }

    @Override
    public Optional<SpoterDataData> findSpoterData(BigDecimal personaId, Integer documentoId, Integer facultadId,
                                                   Integer geograficaId, Integer lectivoId) {
        return spoterDataUseCase.findOptionalByUnique(personaId, documentoId, facultadId, geograficaId, lectivoId)
                .map(data -> MAPPER.convertValue(data, SpoterDataData.class));
    }

    @Override
    public SpoterDataData addSpoterData(SpoterDataData data) {
        return MAPPER.convertValue(spoterDataUseCase.addSpoterData(data.getSpoterDataId(), data.getPersonaId(),
                data.getDocumentoId(), data.getApellido(), data.getNombre(), data.getFacultadId(),
                data.getGeograficaId(), data.getLectivoId(), data.getPlanId(), data.getCarreraId(),
                data.getEmailPersonal(), data.getCelular(), data.getStatus(), data.getMessage(),
                data.getTipoChequeraId(), data.getChequeraSerieId(), data.getAlternativaId()), SpoterDataData.class);
    }

    @Override
    public Optional<LegajoData> findLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        return findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(facultadId, personaId,
                documentoId).map(legajo -> MAPPER.convertValue(legajo, LegajoData.class));
    }

    @Override
    public Optional<CarreraData> findCarrera(Integer facultadId, Integer planId, Integer carreraId) {
        return getCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase
                .getCarreraByFacultadIdAndPlanIdAndCarreraId(facultadId, planId, carreraId)
                .map(carrera -> MAPPER.convertValue(carrera, CarreraData.class));
    }

    @Override
    public Optional<LectivoAlternativaData> findLectivoAlternativa(Integer facultadId, Integer lectivoId,
                                                                   Integer tipoChequeraId, Integer productoId,
                                                                   Integer alternativaId) {
        return getLectivoAlternativaByUniqueUseCase
                .getLectivoAlternativaByUnique(facultadId, lectivoId, tipoChequeraId, productoId, alternativaId)
                .map(la -> MAPPER.convertValue(la, LectivoAlternativaData.class));
    }

    @Override
    public Integer findCursoIdByClaseChequera(Integer claseChequeraId) {
        var curso = getTopCursoByClaseChequeraUseCase.getTopCursoByClaseChequera(claseChequeraId)
                .orElseThrow(() -> new IllegalStateException("Cannot find Curso for clase " + claseChequeraId));
        return curso.getCursoId();
    }

    @Override
    public boolean existsCarreraChequera(Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId,
                                         Integer claseChequeraId, Integer cursoId, Integer geograficaId) {
        return getCarreraChequeraByUniqueUseCase
                .getCarreraChequeraByUnique(facultadId, lectivoId, planId, carreraId, claseChequeraId, cursoId,
                        geograficaId).isPresent();
    }

    @Override
    public EnvioSolicitudCreacionData crearEnvioSolicitud(ChequeraSerieData serie, Long jobId, String origen) {
        var creacion = envioSolicitudUseCase.crear(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId(), jobId, origen);
        var solicitud = creacion.solicitud();
        return new EnvioSolicitudCreacionData(solicitud.getSolicitudId(), creacion.publicar(),
                solicitud.getEstado() != null && "ENVIADO".equals(solicitud.getEstado().name()));
    }

    @Override
    public void track(Long chequeraId) {
        trackChequeraImpresionUseCase.track(chequeraId);
    }

}
