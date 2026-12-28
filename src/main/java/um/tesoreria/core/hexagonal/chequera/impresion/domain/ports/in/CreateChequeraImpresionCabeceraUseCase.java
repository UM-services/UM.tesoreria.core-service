package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;

public interface CreateChequeraImpresionCabeceraUseCase {
    ChequeraImpresionCabecera createChequeraImpresionCabecera(ChequeraImpresionCabecera cabecera);
}
