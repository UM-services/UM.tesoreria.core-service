package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioPublicacion;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioChequeraGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.service.facade.ChequeraService;
import um.tesoreria.core.service.facade.MailChequeraService;

import java.math.BigDecimal;

/**
 * Anticorrupción del slice: compone los servicios existentes (domicilios y los facades legacy de
 * chequeras/correo) para que la capa de aplicación no dependa de ellos.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class EnvioChequeraGatewayAdapter implements EnvioChequeraGateway {

    private final DomicilioService domicilioService;
    private final ChequeraService chequeraService;
    private final MailChequeraService mailChequeraService;

    @Override
    public Integer capturarCorreos(BigDecimal personaId, Integer documentoId) {
        return domicilioService.capture(personaId, documentoId);
    }

    @Override
    public void extenderDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        chequeraService.extendDebito(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public EnvioPublicacion enviarChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                           Integer alternativaId, boolean codigoBarras, Long jobId) {
        String respuesta = mailChequeraService.sendChequera(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId, false, false, codigoBarras, true, codigoBarras, jobId);
        if (MailChequeraService.MENSAJE_YA_ENVIADA.equals(respuesta)) {
            return new EnvioPublicacion(EnvioPublicacion.Estado.YA_ENVIADA, respuesta);
        }
        if (MailChequeraService.MENSAJE_EN_CURSO.equals(respuesta)) {
            return new EnvioPublicacion(EnvioPublicacion.Estado.EN_CURSO, respuesta);
        }
        return new EnvioPublicacion(EnvioPublicacion.Estado.ENCOLADA, respuesta);
    }

    @Override
    public String enviarChequeraIndividual(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                           Integer alternativaId, boolean copiaInformes, boolean codigoBarras) {
        // Mismo contrato que usaba la pantalla de emisión individual contra el sender: contexto
        // MercadoPago bulk y códigos de barras ya refrescados por el core antes de publicar.
        return mailChequeraService.sendChequera(facultadId, tipoChequeraId, chequeraSerieId, alternativaId,
                copiaInformes, false, codigoBarras, true, false, null);
    }
}
