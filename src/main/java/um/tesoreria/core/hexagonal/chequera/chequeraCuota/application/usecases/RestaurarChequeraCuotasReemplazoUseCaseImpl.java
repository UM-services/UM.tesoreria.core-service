package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.RestaurarChequeraCuotasReemplazoUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SaveAllChequeraCuotasUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class RestaurarChequeraCuotasReemplazoUseCaseImpl implements RestaurarChequeraCuotasReemplazoUseCase {

    private final SaveAllChequeraCuotasUseCase saveAllChequeraCuotasUseCase;

    @Override
    public void restaurar(Long chequeraId, List<Cuota> cuotas) {
        saveAllChequeraCuotasUseCase.saveAll(cuotas.stream().map(c -> ChequeraCuota.builder()
                .chequeraId(chequeraId)
                .facultadId(c.facultadId())
                .tipoChequeraId(c.tipoChequeraId())
                .chequeraSerieId(c.chequeraSerieId())
                .productoId(c.productoId())
                .alternativaId(c.alternativaId())
                .cuotaId(c.cuotaId())
                .mes(c.mes())
                .anho(c.anho())
                .arancelTipoId(c.arancelTipoId())
                .vencimiento1(c.vencimiento1())
                .importe1(c.importe1())
                .importe1Original(c.importe1Original())
                .vencimiento2(c.vencimiento2())
                .importe2(c.importe2())
                .importe2Original(c.importe2Original())
                .vencimiento3(c.vencimiento3())
                .importe3(c.importe3())
                .importe3Original(c.importe3Original())
                .codigoBarras(c.codigoBarras())
                .i2Of5(c.i2Of5())
                .pagado(c.pagado())
                .baja(c.baja())
                .manual(c.manual())
                .compensada(c.compensada())
                .tramoId(c.tramoId())
                .build()).toList());
    }
}
