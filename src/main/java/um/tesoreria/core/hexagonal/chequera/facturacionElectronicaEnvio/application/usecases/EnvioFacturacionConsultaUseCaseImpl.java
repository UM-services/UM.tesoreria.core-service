package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.in.EnvioFacturacionConsultaUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class EnvioFacturacionConsultaUseCaseImpl implements EnvioFacturacionConsultaUseCase {

    private final EnvioFacturacionRepository repository;

    @Override
    public List<EnvioFacturacion> findByFacturacionElectronicaIds(List<Long> facturacionElectronicaIds) {
        return repository.findByFacturacionElectronicaIds(facturacionElectronicaIds);
    }
}
