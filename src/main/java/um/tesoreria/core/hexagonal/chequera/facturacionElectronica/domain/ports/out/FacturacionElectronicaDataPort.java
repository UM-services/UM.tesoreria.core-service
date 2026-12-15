package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DatosChequera;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.PagoFacturacionElectronica;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboFacturacionElectronica;

import java.util.List;
import java.util.Optional;

public interface FacturacionElectronicaDataPort {

    Optional<DatosChequera> findChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<PagoFacturacionElectronica> findPagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ReciboFacturacionElectronica> findRecibosByPagoIds(List<Long> chequeraPagoIds);

    Optional<DatosChequera> findChequeraDeRecibo(Long facturacionElectronicaId);
}
