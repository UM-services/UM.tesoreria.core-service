package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.in.CrearPendientesEnvioFacturacionUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out.EnvioFacturacionRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CrearPendientesEnvioFacturacionUseCaseImpl implements CrearPendientesEnvioFacturacionUseCase {

    private final EnvioFacturacionRepository repository;

    @Override
    @Transactional
    public void crearPendientes(List<Long> facturacionElectronicaIds) {
        repository.crearPendientes(facturacionElectronicaIds);
    }
}
