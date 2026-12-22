package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraWithoutAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SpoterChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.RestaurarChequeraCuotasReemplazoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CrearChequeraPagoReemplazoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.ChequeraSerieControlUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CrearChequeraSerieReemplazoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindAllTotalByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.SpoterChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraAlternativaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraTotalReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ControlReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraReemplazoGatewayAdapter implements ChequeraReemplazoGateway {

    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final FindAllTotalByChequeraUseCase findTotalUseCase;
    private final GetChequeraAlternativaByChequeraWithoutAlternativaUseCase findAlternativaUseCase;
    private final FindAllCuotasByChequeraUseCase findCuotaUseCase;
    private final FindPagosByChequeraUseCase findPagoUseCase;
    private final CrearChequeraSerieReemplazoUseCase crearSerieUseCase;
    private final SpoterChequeraTotalUseCase sporterTotalUseCase;
    private final SpoterChequeraAlternativaUseCase sporterAlternativaUseCase;
    private final RestaurarChequeraCuotasReemplazoUseCase restaurarCuotasUseCase;
    private final CrearChequeraPagoReemplazoUseCase crearPagoUseCase;
    private final ChequeraSerieControlUseCase controlUseCase;
    private final ChequeraFacadeUseCase chequeraFacadeUseCase;

    @Override
    public Optional<ChequeraSerieReemplazo> findSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> ChequeraSerieReemplazo.builder()
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .personaId(serie.getPersonaId())
                        .documentoId(serie.getDocumentoId())
                        .lectivoId(serie.getLectivoId())
                        .arancelTipoId(serie.getArancelTipoId() == null ? null : serie.getArancelTipoId().longValue())
                        .cursoId(serie.getCursoId())
                        .asentado(serie.getAsentado() == null ? 0 : serie.getAsentado().intValue())
                        .geograficaId(serie.getGeograficaId())
                        .fecha(serie.getFecha() == null ? OffsetDateTime.now() : serie.getFecha())
                        .cuotasPagadas(serie.getCuotasPagadas() == null ? 0 : serie.getCuotasPagadas())
                        .observaciones(nvl(serie.getObservaciones()))
                        .alternativaId(serie.getAlternativaId())
                        .algoPagado(serie.getAlgoPagado() == null ? (byte) 0 : serie.getAlgoPagado())
                        .tipoImpresionId(serie.getTipoImpresionId())
                        .usuarioId(serie.getUsuarioId())
                        .build());
    }

    @Override
    public List<ChequeraTotalReemplazo> findTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return findTotalUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(total -> ChequeraTotalReemplazo.builder()
                        .facultadId(total.getFacultadId())
                        .tipoChequeraId(total.getTipoChequeraId())
                        .chequeraSerieId(total.getChequeraSerieId())
                        .productoId(total.getProductoId())
                        .total(nvl(total.getTotal()))
                        .pagado(nvl(total.getPagado()))
                        .build())
                .toList();
    }

    @Override
    public List<ChequeraAlternativaReemplazo> findAlternativas(Integer facultadId, Integer tipoChequeraId,
                                                               Long chequeraSerieId) {
        return findAlternativaUseCase.getChequeraAlternativaByChequeraWithoutAlternativa(facultadId, tipoChequeraId,
                        chequeraSerieId).stream()
                .map(alternativa -> ChequeraAlternativaReemplazo.builder()
                        .facultadId(alternativa.getFacultadId())
                        .tipoChequeraId(alternativa.getTipoChequeraId())
                        .chequeraSerieId(alternativa.getChequeraSerieId())
                        .productoId(alternativa.getProductoId())
                        .alternativaId(alternativa.getAlternativaId())
                        .titulo(nvl(alternativa.getTitulo()))
                        .cuotas(alternativa.getCuotas())
                        .build())
                .toList();
    }

    @Override
    public List<ChequeraCuotaReemplazo> findCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return findCuotaUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(cuota -> ChequeraCuotaReemplazo.builder()
                        .facultadId(cuota.getFacultadId())
                        .tipoChequeraId(cuota.getTipoChequeraId())
                        .chequeraSerieId(cuota.getChequeraSerieId())
                        .productoId(cuota.getProductoId())
                        .alternativaId(cuota.getAlternativaId())
                        .cuotaId(cuota.getCuotaId())
                        .mes(nvl(cuota.getMes()))
                        .anho(nvl(cuota.getAnho()))
                        .arancelTipoId(cuota.getArancelTipoId())
                        .vencimiento1(cuota.getVencimiento1())
                        .importe1(nvl(cuota.getImporte1()))
                        .importe1Original(nvl(cuota.getImporte1Original()))
                        .vencimiento2(cuota.getVencimiento2())
                        .importe2(nvl(cuota.getImporte2()))
                        .importe2Original(nvl(cuota.getImporte2Original()))
                        .vencimiento3(cuota.getVencimiento3())
                        .importe3(nvl(cuota.getImporte3()))
                        .importe3Original(nvl(cuota.getImporte3Original()))
                        .codigoBarras(nvl(cuota.getCodigoBarras()))
                        .i2Of5(nvl(cuota.getI2Of5()))
                        .pagado(nvl(cuota.getPagado()))
                        .baja(nvl(cuota.getBaja()))
                        .manual(nvl(cuota.getManual()))
                        .compensada(nvl(cuota.getCompensada()))
                        .tramoId(cuota.getTramoId())
                        .build())
                .toList();
    }

    @Override
    public List<ChequeraPagoReemplazo> findPagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return findPagoUseCase.findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(pago -> ChequeraPagoReemplazo.builder()
                        .facultadId(pago.getFacultadId())
                        .tipoChequeraId(pago.getTipoChequeraId())
                        .chequeraSerieId(pago.getChequeraSerieId())
                        .productoId(pago.getProductoId())
                        .alternativaId(pago.getAlternativaId())
                        .cuotaId(pago.getCuotaId())
                        .orden(nvl(pago.getOrden()))
                        .mes(nvl(pago.getMes()))
                        .anho(nvl(pago.getAnho()))
                        .fecha(pago.getFecha())
                        .acreditacion(pago.getAcreditacion())
                        .importe(nvl(pago.getImporte()))
                        .path(nvl(pago.getPath()))
                        .archivo(nvl(pago.getArchivo()))
                        .observaciones(nvl(pago.getObservaciones()))
                        .archivoBancoId(pago.getArchivoBancoId())
                        .archivoBancoIdAcreditacion(pago.getArchivoBancoIdAcreditacion())
                        .verificador(nvl(pago.getVerificador()))
                        .tipoPagoId(pago.getTipoPagoId())
                        .build())
                .toList();
    }

    @Override
    public Long crearSerie(ChequeraSerieReemplazo serie) {
        return crearSerieUseCase.crear(new CrearChequeraSerieReemplazoUseCase.Solicitud(
                serie.getFacultadId(), serie.getTipoChequeraId(), serie.getChequeraSerieId(),
                serie.getPersonaId(), serie.getDocumentoId(), serie.getLectivoId(),
                serie.getArancelTipoId() == null ? null : serie.getArancelTipoId().intValue(),
                serie.getCursoId(), (byte) serie.getAsentado(), serie.getGeograficaId(), serie.getFecha(),
                serie.getCuotasPagadas(), serie.getObservaciones(), serie.getAlternativaId(),
                serie.getAlgoPagado(), serie.getTipoImpresionId(), serie.getUsuarioId()));
    }

    @Override
    public void crearTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                             List<ChequeraTotalReemplazo> totales) {
        sporterTotalUseCase.saveAll(facultadId, tipoChequeraId, chequeraSerieId, totales.stream()
                .map(total -> new SpoterChequeraTotalUseCase.TotalData(total.getProductoId(),
                        total.getTotal(), total.getPagado()))
                .toList());
    }

    @Override
    public void crearAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                  List<ChequeraAlternativaReemplazo> alternativas) {
        sporterAlternativaUseCase.saveAll(facultadId, tipoChequeraId, chequeraSerieId, alternativas.stream()
                .map(alternativa -> new SpoterChequeraAlternativaUseCase.AlternativaData(
                        alternativa.getProductoId(), alternativa.getAlternativaId(), alternativa.getTitulo(),
                        alternativa.getCuotas()))
                .toList());
    }

    @Override
    public void crearCuotas(Long chequeraId, List<ChequeraCuotaReemplazo> cuotas) {
        restaurarCuotasUseCase.restaurar(chequeraId, cuotas.stream()
                .map(cuota -> new RestaurarChequeraCuotasReemplazoUseCase.Cuota(
                        cuota.getFacultadId(), cuota.getTipoChequeraId(), cuota.getChequeraSerieId(),
                        cuota.getProductoId(), cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(),
                        cuota.getAnho(), cuota.getArancelTipoId(), cuota.getVencimiento1(), cuota.getImporte1(),
                        cuota.getImporte1Original(), cuota.getVencimiento2(), cuota.getImporte2(),
                        cuota.getImporte2Original(), cuota.getVencimiento3(), cuota.getImporte3(),
                        cuota.getImporte3Original(), cuota.getCodigoBarras(), cuota.getI2Of5(),
                        cuota.getPagado(), cuota.getBaja(), cuota.getManual(), cuota.getCompensada(),
                        cuota.getTramoId()))
                .toList());
    }

    @Override
    public void crearPagos(List<ChequeraPagoReemplazo> pagos) {
        pagos.forEach(pago -> crearPagoUseCase.crear(new CrearChequeraPagoReemplazoUseCase.Solicitud(
                pago.getFacultadId(), pago.getTipoChequeraId(), pago.getChequeraSerieId(), pago.getProductoId(),
                pago.getAlternativaId(), pago.getCuotaId(), pago.getOrden(), pago.getMes(), pago.getAnho(),
                pago.getFecha(), pago.getAcreditacion(), pago.getImporte(), pago.getPath(), pago.getArchivo(),
                pago.getObservaciones(), pago.getArchivoBancoId(), pago.getArchivoBancoIdAcreditacion(),
                pago.getVerificador(), pago.getTipoPagoId())));
    }

    @Override
    public ControlReemplazo findOrCreateControl(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        var control = controlUseCase.findOptionalByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseGet(() -> controlUseCase.addControl(facultadId, tipoChequeraId, chequeraSerieId));
        return ControlReemplazo.builder()
                .chequeraSerieControlId(control.getChequeraSerieControlId())
                .facultadId(control.getFacultadId())
                .tipoChequeraId(control.getTipoChequeraId())
                .chequeraSerieId(control.getChequeraSerieId())
                .reemplazada(control.getReemplazada())
                .facultadIdNueva(control.getFacultadIdNueva())
                .tipoChequeraIdNueva(control.getTipoChequeraIdNueva())
                .chequeraSerieIdNueva(control.getChequeraSerieIdNueva())
                .eliminada(control.getEliminada())
                .build();
    }

    @Override
    public void updateControl(ControlReemplazo control) {
        controlUseCase.updateControl(control.getChequeraSerieControlId(), control.getReemplazada(),
                control.getFacultadIdNueva(), control.getTipoChequeraIdNueva(), control.getChequeraSerieIdNueva(),
                control.getEliminada());
    }

    @Override
    public void deleteRowsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        chequeraFacadeUseCase.deleteRowsByChequera(facultadId, tipoChequeraId, chequeraSerieId);
    }

    private static BigDecimal nvl(BigDecimal value) { return value == null ? BigDecimal.ZERO : value; }
    private static String nvl(String value) { return value == null ? "" : value; }
    private static Integer nvl(Integer value) { return value == null ? 0 : value; }
    private static Byte nvl(Byte value) { return value == null ? (byte) 0 : value; }
}
