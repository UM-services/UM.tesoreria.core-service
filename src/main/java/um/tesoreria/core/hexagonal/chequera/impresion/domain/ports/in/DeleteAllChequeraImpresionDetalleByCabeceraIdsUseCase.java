package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import java.util.Collection;

public interface DeleteAllChequeraImpresionDetalleByCabeceraIdsUseCase {
    void deleteAllChequeraImpresionDetalleByCabeceraIds(Collection<Long> chequeraImpresionCabeceraIds);
}
