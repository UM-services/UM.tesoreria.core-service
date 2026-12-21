package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.util.List;

public interface GetAllChequeraImpresionCabeceraByChequeraUseCase {
    List<ChequeraImpresionCabecera> getAllChequeraImpresionCabeceraByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
