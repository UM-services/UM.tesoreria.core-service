package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.SaveAllChequeraCuotasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import jakarta.transaction.Transactional;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SaveAllChequeraCuotasUseCaseImpl implements SaveAllChequeraCuotasUseCase {

    private final ChequeraCuotaRepository repository;
    private final ObjectProvider<UpdateBarrasUseCase> updateBarrasUseCaseProvider;

    @Override
    @Transactional
    public List<ChequeraCuota> saveAll(List<ChequeraCuota> chequeraCuotas) {
        return repository.saveAll(chequeraCuotas);
    }

    @Override
    @Transactional
    public List<ChequeraCuota> saveAllEmision(List<CuotaEmision> datos) {
        if (datos == null || datos.isEmpty()) {
            return List.of();
        }
        return repository.saveAll(datos.stream().map(dato -> ChequeraCuota.builder()
                .chequeraCuotaId(dato.chequeraCuotaId())
                .chequeraId(dato.chequeraId())
                .facultadId(dato.facultadId())
                .tipoChequeraId(dato.tipoChequeraId())
                .chequeraSerieId(dato.chequeraSerieId())
                .productoId(dato.productoId())
                .alternativaId(dato.alternativaId())
                .cuotaId(dato.cuotaId())
                .mes(dato.mes())
                .anho(dato.anho())
                .arancelTipoId(dato.arancelTipoId())
                .vencimiento1(dato.vencimiento1())
                .importe1(dato.importe1())
                .importe1Original(dato.importe1Original())
                .vencimiento2(dato.vencimiento2())
                .importe2(dato.importe2())
                .importe2Original(dato.importe2Original())
                .vencimiento3(dato.vencimiento3())
                .importe3(dato.importe3())
                .importe3Original(dato.importe3Original())
                .codigoBarras(dato.codigoBarras())
                .i2Of5(dato.i2Of5())
                .pagado(dato.pagado())
                .baja(dato.baja())
                .manual(dato.manual())
                .compensada(dato.compensada())
                .tramoId(dato.tramoId())
                .build()).toList());
    }

    @Override
    @Transactional
    public List<ChequeraCuota> saveAllCalculandoCodigoBarras(List<NuevaChequeraCuota> datos) {
        if (datos == null || datos.isEmpty()) {
            return List.of();
        }
        return repository.saveAll(datos.stream().map(dato -> {
            ChequeraCuota cuota = ChequeraCuota.builder()
                    .chequeraId(dato.chequeraId())
                    .facultadId(dato.facultadId())
                    .tipoChequeraId(dato.tipoChequeraId())
                    .chequeraSerieId(dato.chequeraSerieId())
                    .productoId(dato.productoId())
                    .alternativaId(dato.alternativaId())
                    .cuotaId(dato.cuotaId())
                    .mes(dato.mes())
                    .anho(dato.anho())
                    .arancelTipoId(dato.arancelTipoId())
                    .vencimiento1(dato.vencimiento1())
                    .importe1(dato.importe1())
                    .importe1Original(dato.importe1Original())
                    .vencimiento2(dato.vencimiento2())
                    .importe2(dato.importe2())
                    .importe2Original(dato.importe2Original())
                    .vencimiento3(dato.vencimiento3())
                    .importe3(dato.importe3())
                    .importe3Original(dato.importe3Original())
                    .codigoBarras(dato.codigoBarras() == null ? "" : dato.codigoBarras())
                    .i2Of5(dato.i2Of5() == null ? "" : dato.i2Of5())
                    .pagado(dato.pagado())
                    .baja(dato.baja())
                    .manual(dato.manual())
                    .compensada(dato.compensada())
                    .tramoId(dato.tramoId())
                    .build();
            cuota.setCodigoBarras(updateBarrasUseCaseProvider.getObject().calculateCodigoBarras(cuota));
            return cuota;
        }).toList());
    }
}
