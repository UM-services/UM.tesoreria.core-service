package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.FacturacionElectronicaEnvioPort;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.in.CrearPendientesEnvioFacturacionUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FacturacionElectronicaEnvioAdapter implements FacturacionElectronicaEnvioPort {

    private final CrearPendientesEnvioFacturacionUseCase crearPendientesEnvioFacturacionUseCase;

    @Override
    public void crearPendientes(List<Long> facturacionElectronicaIds) {
        crearPendientesEnvioFacturacionUseCase.crearPendientes(facturacionElectronicaIds);
    }
}
