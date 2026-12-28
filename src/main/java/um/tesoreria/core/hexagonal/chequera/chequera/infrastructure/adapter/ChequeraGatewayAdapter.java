package um.tesoreria.core.hexagonal.chequera.chequera.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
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
import java.util.LinkedHashMap;
import java.util.Map;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraGatewayAdapter implements ChequeraGateway {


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

    private static Map<String, Object> productoData(Object productoId, Object nombre) {
        Map<String, Object> producto = new LinkedHashMap<>();
        producto.put("productoId", productoId);
        producto.put("nombre", nombre);
        return producto;
    }

    private static Map<String, Object> tipoPagoData(Object tipoPagoId, Object nombre) {
        Map<String, Object> tipoPago = new LinkedHashMap<>();
        tipoPago.put("tipoPagoId", tipoPagoId);
        tipoPago.put("nombre", nombre);
        return tipoPago;
    }

    @Override
    public ChequeraSerieData findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        var serie = getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));
        return ChequeraSerieData.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .tipoChequeraId(serie.getTipoChequeraId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .arancelTipoId(serie.getArancelTipoId())
                .cursoId(serie.getCursoId())
                .asentado(serie.getAsentado())
                .geograficaId(serie.getGeograficaId())
                .fecha(serie.getFecha())
                .cuotasPagadas(serie.getCuotasPagadas())
                .observaciones(serie.getObservaciones())
                .alternativaId(serie.getAlternativaId())
                .algoPagado(serie.getAlgoPagado())
                .tipoImpresionId(serie.getTipoImpresionId())
                .flagPayperTic(serie.getFlagPayperTic())
                .usuarioId(serie.getUsuarioId())
                .enviado(serie.getEnviado())
                .retenida(serie.getRetenida())
                .version(serie.getVersion())
                .hpum(serie.getHpum())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .build();
    }

    @Override
    public ChequeraSerieData findSerieByChequeraId(Long chequeraId) {
        var serie = getChequeraSerieByIdUseCase.getById(chequeraId)
                .orElseThrow(() -> new IllegalStateException("Cannot find ChequeraSerie " + chequeraId));
        return ChequeraSerieData.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(serie.getFacultadId())
                .tipoChequeraId(serie.getTipoChequeraId())
                .chequeraSerieId(serie.getChequeraSerieId())
                .personaId(serie.getPersonaId())
                .documentoId(serie.getDocumentoId())
                .lectivoId(serie.getLectivoId())
                .arancelTipoId(serie.getArancelTipoId())
                .cursoId(serie.getCursoId())
                .asentado(serie.getAsentado())
                .geograficaId(serie.getGeograficaId())
                .fecha(serie.getFecha())
                .cuotasPagadas(serie.getCuotasPagadas())
                .observaciones(serie.getObservaciones())
                .alternativaId(serie.getAlternativaId())
                .algoPagado(serie.getAlgoPagado())
                .tipoImpresionId(serie.getTipoImpresionId())
                .flagPayperTic(serie.getFlagPayperTic())
                .usuarioId(serie.getUsuarioId())
                .enviado(serie.getEnviado())
                .retenida(serie.getRetenida())
                .version(serie.getVersion())
                .hpum(serie.getHpum())
                .becaPorcentaje(serie.getBecaPorcentaje())
                .becaResolucion(serie.getBecaResolucion())
                .becaFecha(serie.getBecaFecha())
                .becaUserId(serie.getBecaUserId())
                .build();
    }

    @Override
    public Optional<ChequeraSerieData> findLastPreuniversitario(BigDecimal personaId, Integer documentoId,
                                                                Integer facultadId) {
        return getChequeraSerieSpecialQueriesUseCase
                .findLastPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadId(personaId, documentoId, facultadId)
                .map(serie -> ChequeraSerieData.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .arancelTipoId(serie.getArancelTipoId())
                        .cursoId(serie.getCursoId())
                        .asentado(serie.getAsentado())
                        .geograficaId(serie.getGeograficaId())
                        .fecha(serie.getFecha())
                        .cuotasPagadas(serie.getCuotasPagadas())
                        .observaciones(serie.getObservaciones())
                        .alternativaId(serie.getAlternativaId())
                        .algoPagado(serie.getAlgoPagado())
                        .tipoImpresionId(serie.getTipoImpresionId())
                        .flagPayperTic(serie.getFlagPayperTic())
                        .usuarioId(serie.getUsuarioId())
                        .enviado(serie.getEnviado())
                        .retenida(serie.getRetenida())
                        .version(serie.getVersion())
                        .hpum(serie.getHpum())
                        .becaPorcentaje(serie.getBecaPorcentaje())
                        .becaResolucion(serie.getBecaResolucion())
                        .becaFecha(serie.getBecaFecha())
                        .becaUserId(serie.getBecaUserId())
                        .build());
    }

    @Override
    public List<ChequeraSerieData> findSeriesByPersonaFacultadLectivo(BigDecimal personaId, Integer documentoId,
                                                                      Integer facultadId, Integer lectivoId) {
        return getChequeraSerieByPersonaUseCase
                .getAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(personaId, documentoId, facultadId,
                        lectivoId).stream().map(serie -> ChequeraSerieData.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .arancelTipoId(serie.getArancelTipoId())
                        .cursoId(serie.getCursoId())
                        .asentado(serie.getAsentado())
                        .geograficaId(serie.getGeograficaId())
                        .fecha(serie.getFecha())
                        .cuotasPagadas(serie.getCuotasPagadas())
                        .observaciones(serie.getObservaciones())
                        .alternativaId(serie.getAlternativaId())
                        .algoPagado(serie.getAlgoPagado())
                        .tipoImpresionId(serie.getTipoImpresionId())
                        .flagPayperTic(serie.getFlagPayperTic())
                        .usuarioId(serie.getUsuarioId())
                        .enviado(serie.getEnviado())
                        .retenida(serie.getRetenida())
                        .version(serie.getVersion())
                        .hpum(serie.getHpum())
                        .becaPorcentaje(serie.getBecaPorcentaje())
                        .becaResolucion(serie.getBecaResolucion())
                        .becaFecha(serie.getBecaFecha())
                        .becaUserId(serie.getBecaUserId())
                        .build()).toList();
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
                .map(cuota -> ChequeraCuotaData.builder()
                        .chequeraCuotaId(cuota.getChequeraCuotaId())
                        .chequeraId(cuota.getChequeraId())
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .cuotaId(cuota.getCuotaId())
                        .mes(cuota.getMes())
                        .anho(cuota.getAnho())
                        .arancelTipoId(cuota.getArancelTipoId())
                        .vencimiento1(cuota.getVencimiento1())
                        .importe1(cuota.getImporte1())
                        .importe1Original(cuota.getImporte1Original())
                        .vencimiento2(cuota.getVencimiento2())
                        .importe2(cuota.getImporte2())
                        .importe2Original(cuota.getImporte2Original())
                        .vencimiento3(cuota.getVencimiento3())
                        .importe3(cuota.getImporte3())
                        .importe3Original(cuota.getImporte3Original())
                        .codigoBarras(cuota.getCodigoBarras())
                        .i2Of5(cuota.getI2Of5())
                        .pagado(cuota.getPagado())
                        .baja(cuota.getBaja())
                        .manual(cuota.getManual())
                        .compensada(cuota.getCompensada())
                        .tramoId(cuota.getTramoId())
                        .producto(cuota.getProducto() == null ? null : productoData(cuota.getProducto().getProductoId(), cuota.getProducto().getNombre()))
                        .build()).toList();
    }

    @Override
    public List<ChequeraCuotaData> findCuotasConImporte(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId, Integer alternativaId) {
        return findAllByChequeraAlternativaConImporteUseCase
                .findAllByChequeraAlternativaConImporte(facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .stream().map(cuota -> ChequeraCuotaData.builder()
                        .chequeraCuotaId(cuota.getChequeraCuotaId())
                        .chequeraId(cuota.getChequeraId())
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .cuotaId(cuota.getCuotaId())
                        .mes(cuota.getMes())
                        .anho(cuota.getAnho())
                        .arancelTipoId(cuota.getArancelTipoId())
                        .vencimiento1(cuota.getVencimiento1())
                        .importe1(cuota.getImporte1())
                        .importe1Original(cuota.getImporte1Original())
                        .vencimiento2(cuota.getVencimiento2())
                        .importe2(cuota.getImporte2())
                        .importe2Original(cuota.getImporte2Original())
                        .vencimiento3(cuota.getVencimiento3())
                        .importe3(cuota.getImporte3())
                        .importe3Original(cuota.getImporte3Original())
                        .codigoBarras(cuota.getCodigoBarras())
                        .i2Of5(cuota.getI2Of5())
                        .pagado(cuota.getPagado())
                        .baja(cuota.getBaja())
                        .manual(cuota.getManual())
                        .compensada(cuota.getCompensada())
                        .tramoId(cuota.getTramoId())
                        .producto(cuota.getProducto() == null ? null : productoData(cuota.getProducto().getProductoId(), cuota.getProducto().getNombre()))
                        .build()).toList();
    }

    @Override
    public List<ChequeraCuotaData> findCuotasDebidas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer alternativaId, OffsetDateTime referencia) {
        return findAllDebidasUseCase.findAllDebidas(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                referencia).stream().map(cuota -> ChequeraCuotaData.builder()
                        .chequeraCuotaId(cuota.getChequeraCuotaId())
                        .chequeraId(cuota.getChequeraId())
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .cuotaId(cuota.getCuotaId())
                        .mes(cuota.getMes())
                        .anho(cuota.getAnho())
                        .arancelTipoId(cuota.getArancelTipoId())
                        .vencimiento1(cuota.getVencimiento1())
                        .importe1(cuota.getImporte1())
                        .importe1Original(cuota.getImporte1Original())
                        .vencimiento2(cuota.getVencimiento2())
                        .importe2(cuota.getImporte2())
                        .importe2Original(cuota.getImporte2Original())
                        .vencimiento3(cuota.getVencimiento3())
                        .importe3(cuota.getImporte3())
                        .importe3Original(cuota.getImporte3Original())
                        .codigoBarras(cuota.getCodigoBarras())
                        .i2Of5(cuota.getI2Of5())
                        .pagado(cuota.getPagado())
                        .baja(cuota.getBaja())
                        .manual(cuota.getManual())
                        .compensada(cuota.getCompensada())
                        .tramoId(cuota.getTramoId())
                        .producto(cuota.getProducto() == null ? null : productoData(cuota.getProducto().getProductoId(), cuota.getProducto().getNombre()))
                        .build()).toList();
    }

    @Override
    public ChequeraCuotaData findCuotaByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                               Integer productoId, Integer alternativaId, Integer cuotaId) {
        var cuota = getChequeraCuotaByUniqueUseCase.getChequeraCuotaByUnique(facultadId, tipoChequeraId,
                chequeraSerieId, productoId, alternativaId, cuotaId)
                .orElseThrow(() -> new IllegalStateException("Cannot find ChequeraCuota"));
        return ChequeraCuotaData.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .chequeraId(cuota.getChequeraId())
                .facultadId(cuota.getFacultadId())
                .tipoChequeraId(cuota.getTipoChequeraId())
                .chequeraSerieId(cuota.getChequeraSerieId())
                .productoId(cuota.getProductoId())
                .alternativaId(cuota.getAlternativaId())
                .cuotaId(cuota.getCuotaId())
                .mes(cuota.getMes())
                .anho(cuota.getAnho())
                .arancelTipoId(cuota.getArancelTipoId())
                .vencimiento1(cuota.getVencimiento1())
                .importe1(cuota.getImporte1())
                .importe1Original(cuota.getImporte1Original())
                .vencimiento2(cuota.getVencimiento2())
                .importe2(cuota.getImporte2())
                .importe2Original(cuota.getImporte2Original())
                .vencimiento3(cuota.getVencimiento3())
                .importe3(cuota.getImporte3())
                .importe3Original(cuota.getImporte3Original())
                .codigoBarras(cuota.getCodigoBarras())
                .i2Of5(cuota.getI2Of5())
                .pagado(cuota.getPagado())
                .baja(cuota.getBaja())
                .manual(cuota.getManual())
                .compensada(cuota.getCompensada())
                .tramoId(cuota.getTramoId())
                .producto(cuota.getProducto() == null ? null : productoData(cuota.getProducto().getProductoId(), cuota.getProducto().getNombre()))
                .build();
    }

    @Override
    public void deleteCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        deleteAllByChequeraUseCase.deleteAllByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public List<ChequeraPagoData> findPagosByChequera(Integer facultadId, Integer tipoChequeraId,
                                                      Long chequeraSerieId) {
        return findPagosByChequeraUseCase.findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(pago -> ChequeraPagoData.builder()
                        .chequeraPagoId(pago.getChequeraPagoId())
                        .chequeraCuotaId(pago.getChequeraCuotaId())
                        .facultadId(pago.getFacultadId())
                        .tipoChequeraId(pago.getTipoChequeraId())
                        .chequeraSerieId(pago.getChequeraSerieId())
                        .productoId(pago.getProductoId())
                        .alternativaId(pago.getAlternativaId())
                        .cuotaId(pago.getCuotaId())
                        .orden(pago.getOrden())
                        .mes(pago.getMes())
                        .anho(pago.getAnho())
                        .fecha(pago.getFecha())
                        .acreditacion(pago.getAcreditacion())
                        .importe(pago.getImporte())
                        .path(pago.getPath())
                        .archivo(pago.getArchivo())
                        .observaciones(pago.getObservaciones())
                        .archivoBancoId(pago.getArchivoBancoId())
                        .archivoBancoIdAcreditacion(pago.getArchivoBancoIdAcreditacion())
                        .verificador(pago.getVerificador())
                        .tipoPagoId(pago.getTipoPagoId())
                        .idMercadoPago(pago.getIdMercadoPago())
                        .tipoPago(pago.getTipoPago() == null ? null : tipoPagoData(pago.getTipoPago().getTipoPagoId(), pago.getTipoPago().getNombre()))
                        .build()).toList();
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
        return FacultadData.builder()
                .facultadId(facultad.getFacultadId())
                .nombre(facultad.getNombre())
                .apiserver(facultad.getApiserver())
                .apiport(facultad.getApiport())
                .build();
    }

    @Override
    public Optional<FacultadData> findFacultadOptional(Integer facultadId) {
        return getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> FacultadData.builder()
                        .facultadId(facultad.getFacultadId())
                        .nombre(facultad.getNombre())
                        .apiserver(facultad.getApiserver())
                        .apiport(facultad.getApiport())
                        .build());
    }

    @Override
    public TipoChequeraData findTipoChequera(Integer tipoChequeraId) {
        var tipoChequera = getTipoChequeraByIdUseCase.getTipoChequeraById(tipoChequeraId)
                .orElseThrow(() -> new IllegalStateException("Cannot find TipoChequera " + tipoChequeraId));
        return TipoChequeraData.builder()
                .tipoChequeraId(tipoChequera.getTipoChequeraId())
                .nombre(tipoChequera.getNombre())
                .build();
    }

    @Override
    public PersonaData findPersona(BigDecimal personaId, Integer documentoId) {
        var persona = getPersonaByUniqueUseCase.findByUnique(personaId, documentoId);
        return PersonaData.builder()
                .personaId(persona.getPersonaId())
                .documentoId(persona.getDocumentoId())
                .apellido(persona.getApellido())
                .nombre(persona.getNombre())
                .build();
    }

    @Override
    public Optional<PersonaData> findPersonaOptional(BigDecimal personaId, Integer documentoId) {
        try {
            var persona = getPersonaByUniqueUseCase.findByUnique(personaId, documentoId);
            return Optional.of(PersonaData.builder()
                .personaId(persona.getPersonaId())
                .documentoId(persona.getDocumentoId())
                .apellido(persona.getApellido())
                .nombre(persona.getNombre())
                .build());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public PersonaData findPersonaById(BigDecimal personaId) {
        var persona = getPersonaByIdUseCase.findByPersonaId(personaId);
        return PersonaData.builder()
                .personaId(persona.getPersonaId())
                .documentoId(persona.getDocumentoId())
                .apellido(persona.getApellido())
                .nombre(persona.getNombre())
                .build();
    }

    @Override
    public Optional<DomicilioData> findDomicilio(BigDecimal personaId, Integer documentoId) {
        try {
            var domicilio = getDomicilioByUniqueUseCase.getDomicilioByUnique(personaId, documentoId);
            return Optional.of(DomicilioData.builder()
                .domicilioId(domicilio.getDomicilioId())
                .personaId(domicilio.getPersonaId())
                .documentoId(domicilio.getDocumentoId())
                .emailPersonal(domicilio.getEmailPersonal())
                .emailInstitucional(domicilio.getEmailInstitucional())
                .build());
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
                    .map(actualizado -> DomicilioData.builder()
                        .domicilioId(actualizado.getDomicilioId())
                        .personaId(actualizado.getPersonaId())
                        .documentoId(actualizado.getDocumentoId())
                        .emailPersonal(actualizado.getEmailPersonal())
                        .emailInstitucional(actualizado.getEmailInstitucional())
                        .build());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public LectivoData findLectivo(Integer lectivoId) {
        var lectivo = getLectivoByIdUseCase.getLectivoById(lectivoId)
                .orElseThrow(() -> new IllegalStateException("Cannot find Lectivo " + lectivoId));
        return LectivoData.builder()
                .lectivoId(lectivo.getLectivoId())
                .nombre(lectivo.getNombre())
                .fechaInicio(lectivo.getFechaInicio())
                .fechaFinal(lectivo.getFechaFinal())
                .build();
    }

    @Override
    public Optional<LectivoData> findLectivoOptional(Integer lectivoId) {
        return getLectivoByIdUseCase.getLectivoById(lectivoId)
                .map(lectivo -> LectivoData.builder()
                        .lectivoId(lectivo.getLectivoId())
                        .nombre(lectivo.getNombre())
                        .fechaInicio(lectivo.getFechaInicio())
                        .fechaFinal(lectivo.getFechaFinal())
                        .build());
    }

    @Override
    public LectivoData findLectivoByFecha(OffsetDateTime fecha) {
        var lectivo = getLectivoByFechaUseCase.getLectivoByFecha(fecha)
                .orElseThrow(() -> new IllegalStateException("Cannot find Lectivo at " + fecha));
        return LectivoData.builder()
                .lectivoId(lectivo.getLectivoId())
                .nombre(lectivo.getNombre())
                .fechaInicio(lectivo.getFechaInicio())
                .fechaFinal(lectivo.getFechaFinal())
                .build();
    }

    @Override
    public Optional<ArancelTipoData> findArancelTipo(Integer arancelTipoId) {
        return getArancelTipoByIdUseCase.getArancelTipoById(arancelTipoId)
                .map(arancel -> ArancelTipoData.builder()
                        .arancelTipoId(arancel.getArancelTipoId())
                        .descripcion(arancel.getDescripcion())
                        .build());
    }

    @Override
    public Optional<GeograficaData> findGeografica(Integer geograficaId) {
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId)
                .map(geografica -> GeograficaData.builder()
                        .geograficaId(geografica.getGeograficaId())
                        .nombre(geografica.getNombre())
                        .build());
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
            return Optional.of(MercadoPagoContextData.builder()
                .mercadoPagoContextId(context.getMercadoPagoContextId())
                .chequeraCuotaId(context.getChequeraCuotaId())
                .initPoint(context.getInitPoint())
                .fechaVencimiento(context.getFechaVencimiento())
                .importe(context.getImporte())
                .preferenceId(context.getPreferenceId())
                .preference(context.getPreference())
                .activo(context.getActivo())
                .status(context.getStatus())
                .build());
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<DebitoData> findLastDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                               Integer alternativaId) {
        return chequeraDebitoUseCase
                .findOptionalLastByChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .map(debito -> DebitoData.builder()
                        .facultadId(debito.getFacultadId())
                        .tipoChequeraId(debito.getTipoChequeraId())
                        .chequeraSerieId(debito.getChequeraSerieId())
                        .chequeraId(debito.getChequeraId())
                        .productoId(debito.getProductoId())
                        .alternativaId(debito.getAlternativaId())
                        .cuotaId(debito.getCuotaId())
                        .debitoTipoId(debito.getDebitoTipoId())
                        .cbu(debito.getCbu())
                        .numeroTarjeta(debito.getNumeroTarjeta())
                        .observaciones(debito.getObservaciones())
                        .fechaBaja(debito.getFechaBaja())
                        .build());
    }

    @Override
    public List<DebitoData> findDebitosByAlternativa(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     Integer alternativaId, Integer debitoTipoId) {
        return chequeraDebitoUseCase.findAllByAlternativa(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                debitoTipoId).stream().map(debito -> DebitoData.builder()
                        .facultadId(debito.getFacultadId())
                        .tipoChequeraId(debito.getTipoChequeraId())
                        .chequeraSerieId(debito.getChequeraSerieId())
                        .chequeraId(debito.getChequeraId())
                        .productoId(debito.getProductoId())
                        .alternativaId(debito.getAlternativaId())
                        .cuotaId(debito.getCuotaId())
                        .debitoTipoId(debito.getDebitoTipoId())
                        .cbu(debito.getCbu())
                        .numeroTarjeta(debito.getNumeroTarjeta())
                        .observaciones(debito.getObservaciones())
                        .fechaBaja(debito.getFechaBaja())
                        .build()).toList();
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
                .map(data -> SpoterDataData.builder()
                        .spoterDataId(data.getSpoterDataId())
                        .personaId(data.getPersonaId())
                        .documentoId(data.getDocumentoId())
                        .apellido(data.getApellido())
                        .nombre(data.getNombre())
                        .facultadId(data.getFacultadId())
                        .geograficaId(data.getGeograficaId())
                        .lectivoId(data.getLectivoId())
                        .planId(data.getPlanId())
                        .carreraId(data.getCarreraId())
                        .emailPersonal(data.getEmailPersonal())
                        .celular(data.getCelular())
                        .status(data.getStatus())
                        .message(data.getMessage())
                        .tipoChequeraId(data.getTipoChequeraId())
                        .chequeraSerieId(data.getChequeraSerieId())
                        .alternativaId(data.getAlternativaId())
                        .build());
    }

    @Override
    public SpoterDataData addSpoterData(SpoterDataData data) {
        var saved = spoterDataUseCase.addSpoterData(data.getSpoterDataId(), data.getPersonaId(),
                data.getDocumentoId(), data.getApellido(), data.getNombre(), data.getFacultadId(),
                data.getGeograficaId(), data.getLectivoId(), data.getPlanId(), data.getCarreraId(),
                data.getEmailPersonal(), data.getCelular(), data.getStatus(), data.getMessage(),
                data.getTipoChequeraId(), data.getChequeraSerieId(), data.getAlternativaId());
        return SpoterDataData.builder()
                .spoterDataId(saved.getSpoterDataId())
                .personaId(saved.getPersonaId())
                .documentoId(saved.getDocumentoId())
                .apellido(saved.getApellido())
                .nombre(saved.getNombre())
                .facultadId(saved.getFacultadId())
                .geograficaId(saved.getGeograficaId())
                .lectivoId(saved.getLectivoId())
                .planId(saved.getPlanId())
                .carreraId(saved.getCarreraId())
                .emailPersonal(saved.getEmailPersonal())
                .celular(saved.getCelular())
                .status(saved.getStatus())
                .message(saved.getMessage())
                .tipoChequeraId(saved.getTipoChequeraId())
                .chequeraSerieId(saved.getChequeraSerieId())
                .alternativaId(saved.getAlternativaId())
                .build();
    }

    @Override
    public Optional<LegajoData> findLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        return findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(facultadId, personaId,
                documentoId).map(legajo -> LegajoData.builder()
                        .facultadId(legajo.getFacultadId())
                        .planId(legajo.getPlanId())
                        .carreraId(legajo.getCarreraId())
                        .build());
    }

    @Override
    public Optional<CarreraData> findCarrera(Integer facultadId, Integer planId, Integer carreraId) {
        return getCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase
                .getCarreraByFacultadIdAndPlanIdAndCarreraId(facultadId, planId, carreraId)
                .map(carrera -> CarreraData.builder()
                        .nombre(carrera.getNombre())
                        .build());
    }

    @Override
    public Optional<LectivoAlternativaData> findLectivoAlternativa(Integer facultadId, Integer lectivoId,
                                                                   Integer tipoChequeraId, Integer productoId,
                                                                   Integer alternativaId) {
        return getLectivoAlternativaByUniqueUseCase
                .getLectivoAlternativaByUnique(facultadId, lectivoId, tipoChequeraId, productoId, alternativaId)
                .map(la -> LectivoAlternativaData.builder()
                        .titulo(la.getTitulo())
                        .cuotas(la.getCuotas())
                        .build());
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
