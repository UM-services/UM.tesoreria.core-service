package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import java.util.Collection;
import java.util.List;

public interface GetAllChequeraImpresionDetalleByCabeceraIdsUseCase {
    List<ChequeraImpresionDetalle> getAllChequeraImpresionDetalleByCabeceraIds(Collection<Long> chequeraImpresionCabeceraIds);
}
