/**
 * 
 */
package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.exception;

import java.text.MessageFormat;

/**
 * @author daniel
 *
 */
public class ChequeraCuotaException extends RuntimeException {

	public ChequeraCuotaException(Long chequeraCuotaId) {
		super(MessageFormat.format("Cannot find ChequeraCuota {0}", chequeraCuotaId));
	}

	public ChequeraCuotaException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
		super("Cannot find ChequeraSerie " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId);
	}

	public ChequeraCuotaException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
			Integer productoId, Integer alternativaId, Integer cuotaId) {
		super(MessageFormat.format("Cannot find ChequeraCuota {0}/{1}/{2}/{3}/{4}/{5}", facultadId, tipoChequeraId,
				chequeraSerieId, productoId, alternativaId, cuotaId));
	}

    public ChequeraCuotaException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId) {
		super(MessageFormat.format("Cannot find ChequeraCuota {0}/{1}/{2}/{3}", facultadId, tipoChequeraId,
				chequeraSerieId, alternativaId));
    }

    public ChequeraCuotaException(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
			Integer productoId, Integer alternativaId) {
		super(MessageFormat.format("Cannot find ChequeraCuota {0}/{1}/{2}/{3}/{4}", facultadId, tipoChequeraId,
				chequeraSerieId, productoId, alternativaId));
	}
}
