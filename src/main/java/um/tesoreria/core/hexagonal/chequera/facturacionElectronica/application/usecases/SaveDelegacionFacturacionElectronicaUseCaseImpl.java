package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.FacturacionElectronicaChequeraNotFoundException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.CondicionIva;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronicaSolicitud;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.SaveDelegacionFacturacionElectronicaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.DelegacionFacturacionElectronicaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaDataPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.ValidadorEmailPort;

@Component
@RequiredArgsConstructor
public class SaveDelegacionFacturacionElectronicaUseCaseImpl
        implements SaveDelegacionFacturacionElectronicaUseCase {

    private final SedeAccessPort sedeAccessPort;
    private final FacturacionElectronicaDataPort dataPort;
    private final DelegacionFacturacionElectronicaRepository delegacionRepository;
    private final ValidadorEmailPort validadorEmailPort;

    @Override
    @Transactional
    public DelegacionFacturacionElectronica save(Long userId, Integer facultadId, Integer tipoChequeraId,
                                                 Long chequeraSerieId,
                                                 DelegacionFacturacionElectronicaSolicitud solicitud) {
        sedeAccessPort.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
        DatosChequera chequera = dataPort.findChequera(facultadId, tipoChequeraId, chequeraSerieId)
                .orElseThrow(() -> new FacturacionElectronicaChequeraNotFoundException(
                        "No se encontró la chequera " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));
        if (solicitud == null) {
            throw new FacturacionElectronicaChequeraException("Faltan datos de la delegación");
        }

        String cuit = normalizar(solicitud.getCuit()).replace("-", "");
        String razonSocial = normalizar(solicitud.getRazonSocial());
        String domicilio = normalizar(solicitud.getDomicilio());
        String email = normalizar(solicitud.getEmail());
        String condicionIva = normalizar(solicitud.getCondicionIva());

        if (condicionIva.isEmpty()) {
            throw new FacturacionElectronicaChequeraException("Falta Condición IVA");
        }
        if (!CondicionIva.esValida(condicionIva)) {
            throw new FacturacionElectronicaChequeraException("Condición IVA inválida");
        }
        if (!email.isEmpty() && !validadorEmailPort.esValido(email)) {
            throw new FacturacionElectronicaChequeraException("e-mail NO Válido");
        }

        DelegacionFacturacionElectronica existente = delegacionRepository
                .findByChequeraId(chequera.getChequeraId())
                .orElse(null);
        DelegacionFacturacionElectronica guardar = DelegacionFacturacionElectronica.builder()
                .chequeraFacturacionElectronicaId(existente == null
                        ? null
                        : existente.getChequeraFacturacionElectronicaId())
                .chequeraId(chequera.getChequeraId())
                .cuit(cuit)
                .razonSocial(razonSocial)
                .domicilio(domicilio)
                .email(email)
                .condicionIva(condicionIva)
                .build();
        return delegacionRepository.save(guardar);
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
