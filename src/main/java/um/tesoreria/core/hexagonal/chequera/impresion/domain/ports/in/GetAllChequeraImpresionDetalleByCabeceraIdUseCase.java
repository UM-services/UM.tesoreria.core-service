package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import java.util.List;

public interface GetAllChequeraImpresionDetalleByCabeceraIdUseCase {
    List<ChequeraImpresionDetalle> getAllChequeraImpresionDetalleByCabeceraId(Long chequeraImpresionCabeceraId);
}
