package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronicaSolicitud;

public interface SaveDelegacionFacturacionElectronicaUseCase {

    DelegacionFacturacionElectronica save(Long userId, Integer facultadId, Integer tipoChequeraId,
                                          Long chequeraSerieId,
                                          DelegacionFacturacionElectronicaSolicitud solicitud);
}
