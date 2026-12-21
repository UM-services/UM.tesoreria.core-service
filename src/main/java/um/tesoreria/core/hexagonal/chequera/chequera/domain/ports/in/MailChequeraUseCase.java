package um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.SpoterDataResultData;

import java.math.BigDecimal;

public interface MailChequeraUseCase {

    String MENSAJE_ENVIO = "Solicitud de envío en proceso";
    String MENSAJE_YA_ENVIADA = "Chequera ya enviada";
    String MENSAJE_EN_CURSO = "Envío de chequera en curso";
    String MENSAJE_SIN_CORREOS = "ERROR: Sin correos para ENVIAR";

    String sendChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
                        Boolean copiaInformes, Boolean incluyeMatricula, Boolean codigoBarras);

    String sendChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
                        Boolean copiaInformes, Boolean incluyeMatricula, Boolean codigoBarras, Boolean bulk,
                        Boolean actualizarCodigosBarras);

    String sendChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
                        Boolean copiaInformes, Boolean incluyeMatricula, Boolean codigoBarras, Boolean bulk,
                        Boolean actualizarCodigosBarras, Long jobId);

    String sendCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId,
                     Integer productoId, Integer cuotaId, Boolean copiaInformes, Boolean incluyeMatricula);

    String notificaDeudor(BigDecimal personaId, Integer documentoId);

    String notificaDeudorChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    String notaDeudorChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    SpoterDataResultData sendChequeraPreSpoter(SpoterDataData spoterData, Boolean updateMailPersonal,
                                               Boolean responseSinEnvio);

}
