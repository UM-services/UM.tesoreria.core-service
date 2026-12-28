package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.FindChequeraDeReciboUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FindChequeraDeReciboUseCaseImpl implements FindChequeraDeReciboUseCase {

    private final FacturacionElectronicaDataPort dataPort;

    @Override
    public Optional<Chequera> findChequeraDeRecibo(Long facturacionElectronicaId) {
        return dataPort.findChequeraDeRecibo(facturacionElectronicaId)
                .map(datos -> new Chequera(datos.getFacultadId(), datos.getTipoChequeraId(),
                        datos.getChequeraSerieId()));
    }
}
