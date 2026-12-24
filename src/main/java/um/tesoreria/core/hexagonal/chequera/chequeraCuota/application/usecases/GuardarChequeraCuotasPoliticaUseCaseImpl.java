package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.GuardarChequeraCuotasPoliticaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GuardarChequeraCuotasPoliticaUseCaseImpl implements GuardarChequeraCuotasPoliticaUseCase {

    private final ChequeraCuotaRepository repository;

    @Override
    @Transactional
    public void saveAll(List<Cuota> cuotas) {
        if (cuotas == null || cuotas.isEmpty()) {
            return;
        }
        repository.saveAll(cuotas.stream().map(this::toDomain).toList());
    }

    private ChequeraCuota toDomain(Cuota cuota) {
        return ChequeraCuota.builder()
                .chequeraCuotaId(cuota.chequeraCuotaId())
                .chequeraId(cuota.chequeraId())
                .facultadId(cuota.facultadId())
                .tipoChequeraId(cuota.tipoChequeraId())
                .chequeraSerieId(cuota.chequeraSerieId())
                .productoId(cuota.productoId())
                .alternativaId(cuota.alternativaId())
                .cuotaId(cuota.cuotaId())
                .mes(cuota.mes())
                .anho(cuota.anho())
                .arancelTipoId(cuota.arancelTipoId())
                .vencimiento1(cuota.vencimiento1())
                .importe1(cuota.importe1())
                .importe1Original(cuota.importe1Original())
                .vencimiento2(cuota.vencimiento2())
                .importe2(cuota.importe2())
                .importe2Original(cuota.importe2Original())
                .vencimiento3(cuota.vencimiento3())
                .importe3(cuota.importe3())
                .importe3Original(cuota.importe3Original())
                .codigoBarras(cuota.codigoBarras())
                .i2Of5(cuota.i2Of5())
                .pagado(cuota.pagado())
                .baja(cuota.baja())
                .manual(cuota.manual())
                .compensada(cuota.compensada())
                .tramoId(cuota.tramoId())
                .build();
    }
}
