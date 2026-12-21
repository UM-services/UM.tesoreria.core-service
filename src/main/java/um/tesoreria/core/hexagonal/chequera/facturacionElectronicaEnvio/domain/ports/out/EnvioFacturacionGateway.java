package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.ChequeraEnvioFacturacion;

import java.util.Optional;

public interface EnvioFacturacionGateway {
    Optional<ChequeraEnvioFacturacion> findChequeraDeRecibo(Long facturacionElectronicaId);

    void validarChequera(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void validarAlcanceGlobal(Long userId);
}
