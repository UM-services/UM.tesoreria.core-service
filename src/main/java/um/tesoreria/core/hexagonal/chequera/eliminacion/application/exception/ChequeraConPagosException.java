package um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception;

/**
 * La chequera tiene pagos registrados y no puede eliminarse.
 * Paridad con `frmCheqElim.frm` del legacy («No puede ELIMINAR - Chequera con PAGOS asociados»).
 */
public class ChequeraConPagosException extends RuntimeException {

    public ChequeraConPagosException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        super("No se puede eliminar la chequera " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId
                + ": tiene pagos asociados");
    }

}
