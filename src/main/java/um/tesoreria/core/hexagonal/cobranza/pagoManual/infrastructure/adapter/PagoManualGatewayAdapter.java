package um.tesoreria.core.hexagonal.cobranza.pagoManual.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.CreateChequeraPagoManualUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.DeleteChequeraPagoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetChequeraPagoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.GetNextOrdenUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.CuotaPagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManual;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.model.PagoManualNuevo;
import um.tesoreria.core.hexagonal.cobranza.pagoManual.domain.ports.out.PagoManualGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PagoManualGatewayAdapter implements PagoManualGateway {

    private final GetChequeraCuotaByIdUseCase getChequeraCuotaByIdUseCase;
    private final FindPagosByCuotaUseCase findPagosByCuotaUseCase;
    private final GetNextOrdenUseCase getNextOrdenUseCase;
    private final CreateChequeraPagoManualUseCase createChequeraPagoManualUseCase;
    private final GetChequeraPagoByIdUseCase getChequeraPagoByIdUseCase;
    private final DeleteChequeraPagoUseCase deleteChequeraPagoUseCase;
    private final MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;

    @Override
    public Optional<CuotaPagoManual> findCuotaById(Long chequeraCuotaId) {
        return getChequeraCuotaByIdUseCase.getChequeraCuotaById(chequeraCuotaId)
                .map(cuota -> new CuotaPagoManual(cuota.getChequeraCuotaId(), cuota.getFacultadId(),
                        cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                        cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                        cuota.getImporte1(), cuota.getBaja()));
    }

    @Override
    public List<BigDecimal> findImportesByCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                Integer productoId, Integer alternativaId, Integer cuotaId) {
        return findPagosByCuotaUseCase.findPagosByCuota(facultadId, tipoChequeraId, chequeraSerieId,
                        productoId, alternativaId, cuotaId).stream()
                .map(pago -> pago.getImporte())
                .toList();
    }

    @Override
    public Integer nextOrden(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                             Integer productoId, Integer alternativaId, Integer cuotaId) {
        return getNextOrdenUseCase.getNextOrden(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId);
    }

    @Override
    public PagoManual createPago(PagoManualNuevo pago) {
        Long id = createChequeraPagoManualUseCase.createChequeraPago(
                new CreateChequeraPagoManualUseCase.Request(
                        pago.chequeraCuotaId(), pago.facultadId(), pago.tipoChequeraId(), pago.chequeraSerieId(),
                        pago.productoId(), pago.alternativaId(), pago.cuotaId(), pago.orden(), pago.mes(),
                        pago.anho(), pago.fecha(), pago.importe(), pago.observaciones(), "", "", 0,
                        pago.tipoPagoId()));
        return new PagoManual(id, pago.chequeraCuotaId(), pago.facultadId(), pago.tipoChequeraId(),
                pago.chequeraSerieId(), pago.productoId(), pago.alternativaId(), pago.cuotaId(), pago.fecha(),
                pago.importe(), pago.observaciones(), pago.tipoPagoId());
    }

    @Override
    public Optional<PagoManual> findPagoById(Long chequeraPagoId) {
        return getChequeraPagoByIdUseCase.getChequeraPagoById(chequeraPagoId)
                .map(pago -> new PagoManual(pago.getChequeraPagoId(), pago.getChequeraCuotaId(),
                        pago.getFacultadId(), pago.getTipoChequeraId(), pago.getChequeraSerieId(),
                        pago.getProductoId(), pago.getAlternativaId(), pago.getCuotaId(), pago.getFecha(),
                        pago.getImporte(), pago.getObservaciones(), pago.getTipoPagoId()));
    }

    @Override
    public void deletePago(Long chequeraPagoId) {
        deleteChequeraPagoUseCase.deleteChequeraPago(chequeraPagoId);
    }

    @Override
    public void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                           Integer productoId, Integer alternativaId, Integer cuotaId) {
        marcarPagoCuotaUseCase.marcarPago(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId);
    }

    @Override
    public Integer findGeograficaIdByChequeraSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> serie.getGeograficaId())
                .orElse(null);
    }
}
