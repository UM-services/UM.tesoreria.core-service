package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.EnviarReciboFacturacionElectronicaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.EnviadorReciboPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

@Component
@RequiredArgsConstructor
public class EnviarReciboFacturacionElectronicaUseCaseImpl
        implements EnviarReciboFacturacionElectronicaUseCase {

    private final SedeAccessPort sedeAccessPort;
    private final FacturacionElectronicaDataPort dataPort;
    private final EnviadorReciboPort enviadorReciboPort;

    @Override
    public String enviar(Long userId, Long facturacionElectronicaId) {
        DatosChequera chequera = dataPort.findChequeraDeRecibo(facturacionElectronicaId)
                .orElseThrow(() -> new FacturacionElectronicaChequeraNotFoundException(
                        "No se encontró el recibo de facturación electrónica " + facturacionElectronicaId));
        sedeAccessPort.validarChequera(userId, chequera.getFacultadId(), chequera.getTipoChequeraId(),
                chequera.getChequeraSerieId());
        return enviadorReciboPort.enviar(facturacionElectronicaId);
    }
}
