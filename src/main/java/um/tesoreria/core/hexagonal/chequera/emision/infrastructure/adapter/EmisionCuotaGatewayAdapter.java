package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalcularCodigoBarrasCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllByChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SaveAllChequeraCuotasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.FindPagosByCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.IsPagadoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.MarcarPagoCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.CuotaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCuotaGateway;
import um.tesoreria.core.util.CodigoI2of5;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EmisionCuotaGatewayAdapter implements EmisionCuotaGateway {

    private final FindAllCuotasByChequeraUseCase findAllCuotasByChequeraUseCase;
    private final FindAllByChequeraAlternativaUseCase findAllByChequeraAlternativaUseCase;
    private final SaveAllChequeraCuotasUseCase saveAllChequeraCuotasUseCase;
    private final CalcularCodigoBarrasCuotaUseCase calcularCodigoBarrasCuotaUseCase;
    private final IsPagadoUseCase isPagadoUseCase;
    private final MarcarPagoCuotaUseCase marcarPagoCuotaUseCase;
    private final FindPagosByCuotaUseCase findPagosByCuotaUseCase;

    @Override
    public List<CuotaEmision> cuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return findAllCuotasByChequeraUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId)
                .stream()
                .map(cuota -> CuotaEmision.builder()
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
                        .build())
                .toList();
    }

    @Override
    public List<CuotaEmision> cuotasBySerieAlternativa(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId, Integer alternativaId) {
        return findAllByChequeraAlternativaUseCase
                .findAllByChequeraAlternativa(facultadId, tipoChequeraId, chequeraSerieId, alternativaId)
                .stream()
                .map(cuota -> CuotaEmision.builder()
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
                        .build())
                .toList();
    }

    @Override
    public List<CuotaEmision> guardar(List<CuotaEmision> cuotas) {
        if (cuotas == null || cuotas.isEmpty()) {
            return List.of();
        }
        List<SaveAllChequeraCuotasUseCase.CuotaEmision> datos = cuotas.stream().map(cuota -> {
            var barras = calcularCodigoBarrasCuotaUseCase.calcular(
                    new CalcularCodigoBarrasCuotaUseCase.Solicitud(
                            cuota.getFacultadId(), cuota.getTipoChequeraId(), cuota.getChequeraSerieId(),
                            cuota.getProductoId(), cuota.getMes(), cuota.getAnho(), cuota.getCuotaId(),
                            cuota.getImporte1(), cuota.getImporte2(), cuota.getImporte3(),
                            cuota.getVencimiento1(), cuota.getVencimiento2(), cuota.getVencimiento3()));
            return new SaveAllChequeraCuotasUseCase.CuotaEmision(
                    cuota.getChequeraCuotaId(), cuota.getChequeraId(), cuota.getFacultadId(),
                    cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                    cuota.getAlternativaId(), cuota.getCuotaId(), cuota.getMes(), cuota.getAnho(),
                    cuota.getArancelTipoId(), barras.vencimiento1(), cuota.getImporte1(),
                    cuota.getImporte1Original(), barras.vencimiento2(), cuota.getImporte2(),
                    cuota.getImporte2Original(), barras.vencimiento3(), cuota.getImporte3(),
                    cuota.getImporte3Original(), barras.codigoBarras(),
                    CodigoI2of5.codificar(barras.codigoBarras()), cuota.getPagado(), cuota.getBaja(),
                    cuota.getManual(), cuota.getCompensada(), cuota.getTramoId());
        }).toList();
        return saveAllChequeraCuotasUseCase.saveAllEmision(datos).stream()
                .map(cuota -> CuotaEmision.builder()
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
                        .build())
                .toList();
    }

    @Override
    public boolean esPagado(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                            Integer productoId, Integer alternativaId, Integer cuotaId) {
        return isPagadoUseCase.isPagado(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId);
    }

    @Override
    public void marcarPago(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                           Integer productoId, Integer alternativaId, Integer cuotaId) {
        marcarPagoCuotaUseCase.marcarPago(facultadId, tipoChequeraId, chequeraSerieId,
                productoId, alternativaId, cuotaId);
    }

    @Override
    public Optional<OffsetDateTime> fechaPagoOrdenCero(Integer facultadId, Integer tipoChequeraId,
                                                       Long chequeraSerieId, Integer productoId,
                                                       Integer alternativaId, Integer cuotaId) {
        return findPagosByCuotaUseCase.findPagosByCuota(facultadId, tipoChequeraId, chequeraSerieId,
                        productoId, alternativaId, cuotaId).stream()
                .filter(pago -> pago.getOrden() != null && pago.getOrden() == 0)
                .findFirst()
                .map(pago -> pago.getFecha());
    }
}
