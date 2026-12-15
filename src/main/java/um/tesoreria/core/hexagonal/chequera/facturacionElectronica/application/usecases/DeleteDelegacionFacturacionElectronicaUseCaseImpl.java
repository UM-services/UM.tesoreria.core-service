package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.DeleteDelegacionFacturacionElectronicaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

@Component
@RequiredArgsConstructor
public class DeleteDelegacionFacturacionElectronicaUseCaseImpl
        implements DeleteDelegacionFacturacionElectronicaUseCase {

    private final SedeAccessPort sedeAccessPort;
    private final FacturacionElectronicaDataPort dataPort;
    private final DelegacionFacturacionElectronicaRepository delegacionRepository;

    @Override
    @Transactional
    public void delete(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        sedeAccessPort.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
        DatosChequera chequera = dataPort.findChequera(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new FacturacionElectronicaChequeraNotFoundException(
                        "No se encontró la chequera " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));
        DelegacionFacturacionElectronica existente = delegacionRepository
                .findByChequeraId(chequera.getChequeraId())
                .orElseThrow(() -> new FacturacionElectronicaChequeraNotFoundException("SIN Datos"));
        delegacionRepository.deleteById(existente.getChequeraFacturacionElectronicaId());
    }
}
