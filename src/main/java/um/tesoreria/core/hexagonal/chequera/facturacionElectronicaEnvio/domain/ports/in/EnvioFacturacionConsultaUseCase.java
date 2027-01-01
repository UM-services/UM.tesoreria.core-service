package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EnvioFacturacion;

import java.util.List;

public interface EnvioFacturacionConsultaUseCase {
    List<EnvioFacturacion> findByFacturacionElectronicaIds(List<Long> facturacionElectronicaIds);
}
