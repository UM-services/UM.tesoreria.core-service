package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.util.List;

public interface DeleteAllChequeraImpresionCabeceraByIdsUseCase {
    void deleteAllChequeraImpresionCabeceraByIds(List<Long> chequeraImpresionCabeceraIds);
}
