package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception.ChequeraCuotaException;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;
import um.tesoreria.core.util.CodigoI2of5;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class UpdateChequeraCuotaUseCaseImpl implements UpdateChequeraCuotaUseCase {

    private final ChequeraCuotaRepository repository;
    private final UpdateBarrasUseCase updateBarrasUseCase;

    @Override
    public ChequeraCuota update(ChequeraCuota newChequeraCuota, Long chequeraCuotaId) {
        return repository.findByChequeraCuotaId(chequeraCuotaId).map(chequeraCuota -> {
            chequeraCuota = ChequeraCuota.builder()
                    .chequeraCuotaId(chequeraCuotaId)
                    .chequeraId(newChequeraCuota.getChequeraId())
                    .facultadId(newChequeraCuota.getFacultadId())
                    .tipoChequeraId(newChequeraCuota.getTipoChequeraId())
                    .chequeraSerieId(newChequeraCuota.getChequeraSerieId())
                    .productoId(newChequeraCuota.getProductoId())
                    .alternativaId(newChequeraCuota.getAlternativaId())
                    .cuotaId(newChequeraCuota.getCuotaId())
                    .mes(newChequeraCuota.getMes())
                    .anho(newChequeraCuota.getAnho())
                    .arancelTipoId(newChequeraCuota.getArancelTipoId())
                    .vencimiento1(newChequeraCuota.getVencimiento1())
                    .importe1(newChequeraCuota.getImporte1())
                    .importe1Original(newChequeraCuota.getImporte1Original())
                    .vencimiento2(newChequeraCuota.getVencimiento2())
                    .importe2(newChequeraCuota.getImporte2())
                    .importe2Original(newChequeraCuota.getImporte2Original())
                    .vencimiento3(newChequeraCuota.getVencimiento3())
                    .importe3(newChequeraCuota.getImporte3())
                    .importe3Original(newChequeraCuota.getImporte3Original())
                    .codigoBarras(newChequeraCuota.getCodigoBarras())
                    .i2Of5(newChequeraCuota.getI2Of5())
                    .pagado(newChequeraCuota.getPagado())
                    .baja(newChequeraCuota.getBaja())
                    .manual(newChequeraCuota.getManual())
                    .compensada(newChequeraCuota.getCompensada())
                    .tramoId(newChequeraCuota.getTramoId())
                    .build();
            recalcularCodigoBarras(chequeraCuota);
            return repository.save(chequeraCuota);
        }).orElseThrow(() -> new ChequeraCuotaException(chequeraCuotaId));
    }

    @Override
    public void updateVencimientos(Long chequeraCuotaId, java.time.OffsetDateTime vencimiento1,
                                   java.time.OffsetDateTime vencimiento2,
                                   java.time.OffsetDateTime vencimiento3) {
        ChequeraCuota chequeraCuota = repository.findByChequeraCuotaId(chequeraCuotaId)
                .orElseThrow(() -> new ChequeraCuotaException(chequeraCuotaId));
        chequeraCuota.setVencimiento1(vencimiento1);
        chequeraCuota.setVencimiento2(vencimiento2);
        chequeraCuota.setVencimiento3(vencimiento3);
        recalcularCodigoBarras(chequeraCuota);
        repository.save(chequeraCuota);
    }

    /**
     * Cualquier actualización de importes o vencimientos debe recalcular el código de barras.
     * El que venga en el request puede estar viejo (o vacío); el código es un dato derivado.
     */
    private void recalcularCodigoBarras(ChequeraCuota chequeraCuota) {
        if (chequeraCuota.getImporte1() == null || chequeraCuota.getImporte2() == null
                || chequeraCuota.getImporte3() == null
                || chequeraCuota.getImporte1().compareTo(BigDecimal.ZERO) <= 0
                || chequeraCuota.getVencimiento1() == null
                || chequeraCuota.getVencimiento2() == null
                || chequeraCuota.getVencimiento3() == null) {
            return;
        }
        String codigoBarras = updateBarrasUseCase.calculateCodigoBarras(chequeraCuota);
        chequeraCuota.setCodigoBarras(codigoBarras);
        chequeraCuota.setI2Of5(CodigoI2of5.codificar(codigoBarras));
    }
}
