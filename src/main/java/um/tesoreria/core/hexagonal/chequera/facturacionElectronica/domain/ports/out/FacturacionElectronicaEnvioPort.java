package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

import java.util.List;

public interface FacturacionElectronicaEnvioPort {

    void crearPendientes(List<Long> facturacionElectronicaIds);
}
