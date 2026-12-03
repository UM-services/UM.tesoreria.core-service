package um.tesoreria.core.hexagonal.chequera.envio.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.envio.application.exception.EnvioException;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitud;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.ReenviarChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioChequeraGateway;

/**
 * Reenvío deliberado de una chequera desde la auditoría o desde la emisión individual.
 *
 * <p>El ledger tiene una sola solicitud por chequera: si ya está {@code ENVIADO} (o agotó los
 * intentos) se reactiva antes de publicar, porque el evento de envío sería un no-op. La misma
 * operación sirve para el primer envío: si no hay solicitud, se crea en {@code PENDIENTE}.</p>
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReenviarChequeraService implements ReenviarChequeraUseCase {

    private final ChequeraSerieService chequeraSerieService;
    private final EnvioSolicitudService envioSolicitudService;
    private final UpdateBarrasUseCase updateBarrasUseCase;
    private final EnvioChequeraGateway gateway;
    private final SedeAccessValidator sedeAccessValidator;

    @Override
    public EnvioSolicitud reenviar(Long chequeraId, Boolean copiaInformes, Boolean codigoBarras,
                                   Long userId) {
        log.debug("\n\nProcessing ReenviarChequeraService.reenviar {}\n\n", chequeraId);
        if (chequeraId == null) {
            throw new EnvioException("ENVIO_FILTRO_INVALIDO", "Falta la chequera a reenviar");
        }
        ChequeraSerie serie = chequeraSerieService.findByChequeraId(chequeraId);
        var usuario = sedeAccessValidator.validarChequera(userId, serie.getFacultadId(),
                serie.getTipoChequeraId(), serie.getChequeraSerieId());
        String operador = usuario.getLogin();

        var creacion = envioSolicitudService.crear(serie, null, "MANUAL", operador);
        if (!creacion.publicar()) {
            envioSolicitudService.reactivar(creacion.solicitud().getSolicitudId(), operador);
        }

        if (Boolean.TRUE.equals(codigoBarras)) {
            updateBarrasUseCase.updateBarras(serie.getFacultadId(), serie.getTipoChequeraId(),
                    serie.getChequeraSerieId());
        }
        gateway.enviarChequeraIndividual(serie.getFacultadId(), serie.getTipoChequeraId(),
                serie.getChequeraSerieId(), serie.getAlternativaId(),
                Boolean.TRUE.equals(copiaInformes), Boolean.TRUE.equals(codigoBarras));

        log.info("Envío chequera: reenvío disparado para chequera {}", chequeraId);
        return envioSolicitudService.consultar(creacion.solicitud().getSolicitudId());
    }

}
