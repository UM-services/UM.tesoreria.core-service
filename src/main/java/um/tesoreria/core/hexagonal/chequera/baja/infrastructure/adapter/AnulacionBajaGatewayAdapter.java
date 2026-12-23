package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out.AnulacionBajaGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateTotalCuotasActivasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalculateTotalCuotasPagadasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindAllCuotasByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GetChequeraCuotaByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.FindByUniqueChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.UpdateChequeraTotalUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AnulacionBajaGatewayAdapter implements AnulacionBajaGateway {

    private final FindAllCuotasByChequeraUseCase findCuotasUseCase;
    private final GetChequeraCuotaByIdUseCase getCuotaByIdUseCase;
    private final UpdateChequeraCuotaUseCase updateCuotaUseCase;
    private final CalculateTotalCuotasActivasUseCase calculateTotalCuotasActivasUseCase;
    private final CalculateTotalCuotasPagadasUseCase calculateTotalCuotasPagadasUseCase;
    private final FindByUniqueChequeraTotalUseCase findByUniqueChequeraTotalUseCase;
    private final UpdateChequeraTotalUseCase updateChequeraTotalUseCase;

    @Override
    public List<CuotaBaja> findCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return findCuotasUseCase.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .map(cuota -> new CuotaBaja(cuota.getChequeraCuotaId(), cuota.getFacultadId(),
                        cuota.getTipoChequeraId(), cuota.getChequeraSerieId(), cuota.getProductoId(),
                        cuota.getAlternativaId(), cuota.getCuotaId()))
                .toList();
    }

    @Override
    public void marcarCuotaActiva(Long chequeraCuotaId) {
        var cuota = getCuotaByIdUseCase.getChequeraCuotaById(chequeraCuotaId).orElseThrow();
        cuota.setBaja((byte) 0);
        updateCuotaUseCase.update(cuota, chequeraCuotaId);
    }

    @Override
    public void recalcularTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                Integer productoId, Integer alternativaId) {
        findByUniqueChequeraTotalUseCase.findByUnique(facultadId, tipoChequeraId, chequeraSerieId, productoId)
                .ifPresent(total -> {
                    total.setTotal(calculateTotalCuotasActivasUseCase.calculateTotalCuotasActivas(
                            facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId));
                    total.setPagado(calculateTotalCuotasPagadasUseCase.calculateTotalCuotasPagadas(
                            facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId));
                    updateChequeraTotalUseCase.update(total, total.getChequeraTotalId());
                });
    }

}
