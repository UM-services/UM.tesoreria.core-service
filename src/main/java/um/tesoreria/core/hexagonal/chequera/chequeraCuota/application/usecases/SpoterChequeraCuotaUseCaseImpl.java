package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SaveAllChequeraCuotasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SpoterChequeraCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SpoterChequeraCuotaUseCaseImpl implements SpoterChequeraCuotaUseCase {
    private final UpdateBarrasUseCase updateBarrasUseCase;
    private final SaveAllChequeraCuotasUseCase saveAllChequeraCuotasUseCase;

    @Override
    public void saveAll(List<CuotaData> cuotas) {
        List<ChequeraCuota> domains = cuotas.stream().map(c -> ChequeraCuota.builder()
                .chequeraId(c.chequeraId()).facultadId(c.facultadId()).tipoChequeraId(c.tipoChequeraId())
                .chequeraSerieId(c.chequeraSerieId()).productoId(c.productoId())
                .alternativaId(c.alternativaId()).cuotaId(c.cuotaId()).mes(c.mes()).anho(c.anho())
                .arancelTipoId(c.arancelTipoId()).vencimiento1(c.vencimiento1()).importe1(c.importe1())
                .importe1Original(c.importe1()).vencimiento2(c.vencimiento2()).importe2(c.importe2())
                .importe2Original(c.importe2()).vencimiento3(c.vencimiento3()).importe3(c.importe3())
                .importe3Original(c.importe3()).codigoBarras("").i2Of5("").pagado((byte) 0).baja((byte) 0)
                .manual((byte) 0).compensada((byte) 0).tramoId(0).build()).toList();
        for (ChequeraCuota cuota : domains) {
            cuota.setCodigoBarras(updateBarrasUseCase.calculateCodigoBarras(cuota));
        }
        saveAllChequeraCuotasUseCase.saveAll(domains);
    }
}
