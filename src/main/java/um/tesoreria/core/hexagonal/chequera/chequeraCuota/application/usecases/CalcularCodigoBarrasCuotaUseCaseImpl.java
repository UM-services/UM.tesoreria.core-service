package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalcularCodigoBarrasCuotaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;

@Component
@RequiredArgsConstructor
public class CalcularCodigoBarrasCuotaUseCaseImpl implements CalcularCodigoBarrasCuotaUseCase {

    private final UpdateBarrasUseCase updateBarrasUseCase;

    @Override
    public Resultado calcular(Solicitud solicitud) {
        ChequeraCuota cuota = ChequeraCuota.builder()
                .facultadId(solicitud.facultadId())
                .tipoChequeraId(solicitud.tipoChequeraId())
                .chequeraSerieId(solicitud.chequeraSerieId())
                .productoId(solicitud.productoId())
                .mes(solicitud.mes())
                .anho(solicitud.anho() == null ? 0 : solicitud.anho())
                .cuotaId(solicitud.cuotaId())
                .importe1(solicitud.importe1())
                .importe2(solicitud.importe2())
                .importe3(solicitud.importe3())
                .vencimiento1(solicitud.vencimiento1())
                .vencimiento2(solicitud.vencimiento2())
                .vencimiento3(solicitud.vencimiento3())
                .build();
        String codigoBarras = updateBarrasUseCase.calculateCodigoBarras(cuota);
        return new Resultado(codigoBarras, cuota.getVencimiento1(), cuota.getVencimiento2(),
                cuota.getVencimiento3());
    }
}
