package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DetalleFacturacionElectronica;

public interface GetDetalleFacturacionElectronicaUseCase {

    DetalleFacturacionElectronica get(Long userId, Integer facultadId, Integer tipoChequeraId,
                                      Long chequeraSerieId);
}
