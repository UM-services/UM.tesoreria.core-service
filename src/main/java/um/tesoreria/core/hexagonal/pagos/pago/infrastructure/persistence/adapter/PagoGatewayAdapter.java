package um.tesoreria.core.hexagonal.pagos.pago.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ChequeraPagoAsientoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoSolicitudUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByTipoPagoAndFechaAcreditacionUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByTipoPagoAndFechaPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdMercadoPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetNextOrdenUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.in.FindChequeraPagoReemplazosByTipoPagoAndFechaUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.FindByMercadoPagoContextIdUseCase;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.UpdateMercadoPagoContextChequeraPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.pago.domain.ports.out.PagoGateway;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PagoGatewayAdapter implements PagoGateway {

    private final FindPagosByTipoPagoAndFechaAcreditacionUseCase findAcreditacionUseCase;
    private final FindPagosByTipoPagoAndFechaPagoUseCase findPagoUseCase;
    private final FindChequeraPagoReemplazosByTipoPagoAndFechaUseCase findReemplazosUseCase;
    private final ChequeraPagoAsientoUseCase chequeraPagoAsientoUseCase;
    private final FindByMercadoPagoContextIdUseCase findMercadoPagoContextUseCase;
    private final UpdateMercadoPagoContextChequeraPagoUseCase updateMercadoPagoContextChequeraPagoUseCase;
    private final GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase;
    private final GetChequeraPagoByIdMercadoPagoUseCase getChequeraPagoByIdMercadoPagoUseCase;
    private final GetNextOrdenUseCase getNextOrdenUseCase;
    private final CreateChequeraPagoSolicitudUseCase createChequeraPagoSolicitudUseCase;
    private final MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;

    @Override
    public List<PagoData> findPagosByTipoPagoAndFechaAcreditacion(Integer tipoPagoId, OffsetDateTime fecha) {
        return findAcreditacionUseCase.findPagosByTipoPagoAndFechaAcreditacion(tipoPagoId, fecha).stream()
                .map(p -> mapPago(p.getChequeraPagoId(), p.getChequeraCuotaId(), p.getFacultadId(),
                        p.getTipoChequeraId(), p.getChequeraSerieId(), p.getProductoId(),
                        p.getAlternativaId(), p.getCuotaId(), p.getOrden(), p.getMes(), p.getAnho(),
                        p.getFecha(), p.getAcreditacion(), p.getImporte(), p.getPath(), p.getArchivo(),
                        p.getObservaciones(), p.getArchivoBancoId(), p.getArchivoBancoIdAcreditacion(),
                        p.getVerificador(), p.getTipoPagoId(), p.getIdMercadoPago()))
                .toList();
    }

    @Override
    public List<PagoData> findPagosByTipoPagoAndFechaPago(Integer tipoPagoId, OffsetDateTime fecha) {
        return findPagoUseCase.findPagosByTipoPagoAndFechaPago(tipoPagoId, fecha).stream()
                .map(p -> mapPago(p.getChequeraPagoId(), p.getChequeraCuotaId(), p.getFacultadId(),
                        p.getTipoChequeraId(), p.getChequeraSerieId(), p.getProductoId(),
                        p.getAlternativaId(), p.getCuotaId(), p.getOrden(), p.getMes(), p.getAnho(),
                        p.getFecha(), p.getAcreditacion(), p.getImporte(), p.getPath(), p.getArchivo(),
                        p.getObservaciones(), p.getArchivoBancoId(), p.getArchivoBancoIdAcreditacion(),
                        p.getVerificador(), p.getTipoPagoId(), p.getIdMercadoPago()))
                .toList();
    }

    private static PagoData mapPago(Long chequeraPagoId, Long chequeraCuotaId, Integer facultadId,
                                    Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
                                    Integer alternativaId, Integer cuotaId, Integer orden, Integer mes,
                                    Integer anho, OffsetDateTime fecha, OffsetDateTime acreditacion,
                                    java.math.BigDecimal importe, String path, String archivo,
                                    String observaciones, Long archivoBancoId, Long archivoBancoIdAcreditacion,
                                    Integer verificador, Integer tipoPagoId, String idMercadoPago) {
        return new PagoData(chequeraPagoId, chequeraCuotaId, facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId, orden, mes, anho, fecha, acreditacion, importe, path,
                archivo, observaciones, archivoBancoId, archivoBancoIdAcreditacion, verificador, tipoPagoId,
                idMercadoPago);
    }

    @Override
    public List<ReemplazoData> findReemplazosByTipoPagoAndFechaAcreditacion(Integer tipoPagoId,
                                                                           OffsetDateTime fecha) {
        return findReemplazosUseCase.findReemplazos(tipoPagoId, fecha).stream()
                .map(r -> new ReemplazoData(r.getChequeraPagoReemplazoId(), r.getFacultadId(),
                        r.getTipoChequeraId(), r.getChequeraSerieId(), r.getProductoId(), r.getAlternativaId(),
                        r.getCuotaId(), r.getOrden(), r.getAcreditacion(), r.getImporte(), r.getTipoPagoId()))
                .toList();
    }

    @Override
    public List<AsientoData> findAsientosByTipoPagoAndFecha(Integer tipoPagoId, OffsetDateTime fecha) {
        return chequeraPagoAsientoUseCase.findAllByTipoPagoIdAndFecha(tipoPagoId, fecha).stream()
                .map(a -> new AsientoData(a.getFecha(), a.getCuenta(), a.getDebita(), a.getImporte()))
                .toList();
    }

    @Override
    public MercadoPagoContextData findMercadoPagoContext(Long mercadoPagoContextId) {
        var context = findMercadoPagoContextUseCase.findByMercadoPagoContextId(mercadoPagoContextId);
        return new MercadoPagoContextData(context.getMercadoPagoContextId(), context.getChequeraCuotaId(),
                context.getIdMercadoPago(), context.getFechaPago(), context.getFechaAcreditacion(),
                context.getImportePagado());
    }

    @Override
    public void updateMercadoPagoContextChequeraPago(Long mercadoPagoContextId, Long chequeraPagoId) {
        updateMercadoPagoContextChequeraPagoUseCase.updateChequeraPagoId(mercadoPagoContextId, chequeraPagoId);
    }

    @Override
    public ChequeraCuotaData findChequeraCuota(Long chequeraCuotaId) {
        var cuota = getChequeraCuotaByIdUseCase.getChequeraCuotaById(chequeraCuotaId)
                .orElseThrow(() -> new IllegalStateException("Cannot find ChequeraCuota " + chequeraCuotaId));
        return new ChequeraCuotaData(cuota.getChequeraCuotaId(), cuota.getFacultadId(),
                cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                cuota.getPagado());
    }

    @Override
    public Optional<PagoData> findPagoByIdMercadoPago(String idMercadoPago) {
        return getChequeraPagoByIdMercadoPagoUseCase.getChequeraPagoByIdMercadoPago(idMercadoPago)
                .map(p -> mapPago(p.getChequeraPagoId(), p.getChequeraCuotaId(), p.getFacultadId(),
                        p.getTipoChequeraId(), p.getChequeraSerieId(), p.getProductoId(),
                        p.getAlternativaId(), p.getCuotaId(), p.getOrden(), p.getMes(), p.getAnho(),
                        p.getFecha(), p.getAcreditacion(), p.getImporte(), p.getPath(), p.getArchivo(),
                        p.getObservaciones(), p.getArchivoBancoId(), p.getArchivoBancoIdAcreditacion(),
                        p.getVerificador(), p.getTipoPagoId(), p.getIdMercadoPago()));
    }

    @Override
    public Integer nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                             Integer productoId, Integer alternativaId, Integer cuotaId) {
        return getNextOrdenUseCase.getNextOrden(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId);
    }

    @Override
    public PagoData createPago(PagoCreateData request) {
        Long id = createChequeraPagoSolicitudUseCase.createChequeraPago(
                new CreateChequeraPagoSolicitudUseCase.Request(
                        request.chequeraCuotaId(), request.facultadId(), request.tipoChequeraId(),
                        request.chequeraSerieId(), request.productoId(), request.alternativaId(),
                        request.cuotaId(), request.orden(), request.mes(), request.anho(), request.fecha(),
                        request.acreditacion(), request.importe(), request.tipoPagoId(),
                        request.idMercadoPago(), request.archivo()));
        return new PagoData(id, request.chequeraCuotaId(), request.facultadId(), request.tipoChequeraId(),
                request.chequeraSerieId(), request.productoId(), request.alternativaId(), request.cuotaId(),
                request.orden(), request.mes(), request.anho(), request.fecha(), request.acreditacion(),
                request.importe(), "", request.archivo(), "", null, null, 0, request.tipoPagoId(),
                request.idMercadoPago());
    }

    @Override
    public void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                           Integer productoId, Integer alternativaId, Integer cuotaId) {
        marcarPagoCuotaUseCase.marcarPago(facultadId, tipoChequeraId, chequeraSerieId, productoId,
                alternativaId, cuotaId);
    }
}
