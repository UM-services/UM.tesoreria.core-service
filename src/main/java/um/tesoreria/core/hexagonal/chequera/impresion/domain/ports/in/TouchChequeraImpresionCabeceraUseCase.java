package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.time.OffsetDateTime;

public interface TouchChequeraImpresionCabeceraUseCase {
    ChequeraImpresionCabecera touchChequeraImpresionCabecera(ChequeraImpresionCabecera cabecera, OffsetDateTime fecha);
}
