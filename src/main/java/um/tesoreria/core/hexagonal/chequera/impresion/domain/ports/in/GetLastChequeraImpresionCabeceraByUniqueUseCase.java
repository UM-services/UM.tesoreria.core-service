package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.util.Optional;

public interface GetLastChequeraImpresionCabeceraByUniqueUseCase {
    Optional<ChequeraImpresionCabecera> getLastChequeraImpresionCabeceraByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
