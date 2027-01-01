package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionAlternativaData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCuotaData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionSerieData;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionTotalData;

import java.util.List;

public interface ChequeraImpresionTrackingGateway {

    ChequeraImpresionSerieData findSerieByChequeraId(Long chequeraId);

    List<ChequeraImpresionCuotaData> findCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                Integer alternativaId);

    List<ChequeraImpresionTotalData> findTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraImpresionAlternativaData> findAlternativas(Integer facultadId, Integer tipoChequeraId,
                                                             Long chequeraSerieId, Integer alternativaId);

}
