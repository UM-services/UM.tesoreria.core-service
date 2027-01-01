package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.ChequeraFacadeUseCase;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.MailChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.MarkSentUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioPublicacion;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioChequeraGateway;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CaptureDomicilioUseCase;

import java.math.BigDecimal;

/**
 * Anticorrupción del slice: compone los puertos públicos de chequeras/correo y domicilios para
 * que la capa de aplicación no dependa de sus implementaciones.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class EnvioChequeraGatewayAdapter implements EnvioChequeraGateway {

    private final CaptureDomicilioUseCase captureDomicilioUseCase;
    private final ObjectProvider<ChequeraFacadeUseCase> chequeraFacadeUseCase;
    private final ObjectProvider<MailChequeraUseCase> mailChequeraUseCase;
    private final GetChequeraSerieByUniqueUseCase getChequeraSerieByUniqueUseCase;
    private final GetChequeraSerieByIdUseCase getChequeraSerieByIdUseCase;
    private final MarkSentUseCase markSentUseCase;
    private final UpdateBarrasUseCase updateBarrasUseCase;

    @Override
    public Integer capturarCorreos(BigDecimal personaId, Integer documentoId) {
        return captureDomicilioUseCase.capture(personaId, documentoId);
    }

    @Override
    public void extenderDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        chequeraFacadeUseCase.getObject().extendDebito(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public EnvioPublicacion enviarChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                           Integer alternativaId, boolean codigoBarras, Long jobId) {
        String respuesta = mailChequeraUseCase.getObject().sendChequera(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId, false, false, codigoBarras, true, codigoBarras, jobId);
        if (MailChequeraUseCase.MENSAJE_YA_ENVIADA.equals(respuesta)) {
            return new EnvioPublicacion(EnvioPublicacion.Estado.YA_ENVIADA, respuesta);
        }
        if (MailChequeraUseCase.MENSAJE_EN_CURSO.equals(respuesta)) {
            return new EnvioPublicacion(EnvioPublicacion.Estado.EN_CURSO, respuesta);
        }
        return new EnvioPublicacion(EnvioPublicacion.Estado.ENCOLADA, respuesta);
    }

    @Override
    public String enviarChequeraIndividual(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                           Integer alternativaId, boolean copiaInformes, boolean codigoBarras) {
        // Mismo contrato que usaba la pantalla de emisión individual contra el sender: contexto
        // MercadoPago bulk y códigos de barras ya refrescados por el core antes de publicar.
        return mailChequeraUseCase.getObject().sendChequera(facultadId, tipoChequeraId, chequeraSerieId,
                alternativaId, copiaInformes, false, codigoBarras, true, false, null);
    }

    @Override
    public EnvioChequeraSerie findSerieByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getChequeraSerieByUniqueUseCase.getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(serie -> EnvioChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .alternativaId(serie.getAlternativaId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .enviado(serie.getEnviado())
                        .build())
                .orElseThrow(() -> new EnvioException("ENVIO_CHEQUERA_INEXISTENTE",
                        "No existe la chequera " + facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId));
    }

    @Override
    public EnvioChequeraSerie findSerieByChequeraId(Long chequeraId) {
        return getChequeraSerieByIdUseCase.getById(chequeraId)
                .map(serie -> EnvioChequeraSerie.builder()
                        .chequeraId(serie.getChequeraId())
                        .facultadId(serie.getFacultadId())
                        .tipoChequeraId(serie.getTipoChequeraId())
                        .chequeraSerieId(serie.getChequeraSerieId())
                        .alternativaId(serie.getAlternativaId())
                        .lectivoId(serie.getLectivoId())
                        .geograficaId(serie.getGeograficaId())
                        .enviado(serie.getEnviado())
                        .build())
                .orElseThrow(() -> new EnvioException("ENVIO_CHEQUERA_INEXISTENTE",
                        "No existe la chequera " + chequeraId));
    }

    @Override
    public void markSerieSent(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        markSentUseCase.markSent(facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void actualizarBarras(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        updateBarrasUseCase.updateBarras(facultadId, tipoChequeraId, chequeraSerieId);
    }

}
