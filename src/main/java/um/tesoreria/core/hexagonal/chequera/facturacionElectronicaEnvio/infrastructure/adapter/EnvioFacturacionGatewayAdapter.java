package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FindChequeraDeReciboUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.SedeAccessUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ChequeraEnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionGateway;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EnvioFacturacionGatewayAdapter implements EnvioFacturacionGateway {

    private final FindChequeraDeReciboUseCase findChequeraDeReciboUseCase;
    private final SedeAccessUseCase sedeAccessUseCase;

    @Override
    public Optional<ChequeraEnvioFacturacion> findChequeraDeRecibo(Long facturacionElectronicaId) {
        return findChequeraDeReciboUseCase.findChequeraDeRecibo(facturacionElectronicaId)
                .map(chequera -> new ChequeraEnvioFacturacion(chequera.facultadId(),
                        chequera.tipoChequeraId(), chequera.chequeraSerieId()));
    }

    @Override
    public void validarChequera(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        sedeAccessUseCase.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void validarAlcanceGlobal(Long userId) {
        sedeAccessUseCase.validarAlcanceGlobal(userId);
    }
}
