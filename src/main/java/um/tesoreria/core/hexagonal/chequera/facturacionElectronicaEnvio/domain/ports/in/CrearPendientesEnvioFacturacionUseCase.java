package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.in;

import java.util.List;

public interface CrearPendientesEnvioFacturacionUseCase {

    void crearPendientes(List<Long> facturacionElectronicaIds);
}
