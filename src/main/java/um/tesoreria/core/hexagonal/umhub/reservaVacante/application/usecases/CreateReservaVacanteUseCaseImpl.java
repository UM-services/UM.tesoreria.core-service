package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.service.ReservaVacanteRegistrada;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.service.ReservaVacanteRegistroService;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.SolicitudReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.CreateReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacantePreferenceGateway;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Orquesta el alta de una reserva de vacante. No es transaccional a propósito:
 * {@link ReservaVacanteRegistroService#registrar} commitea la reserva y el contexto de Mercado
 * Pago antes de pedir la preferencia por HTTP; si esa llamada falla, la reserva se marca como
 * {@code preferencia_fallida} mediante la compensación transaccional.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class CreateReservaVacanteUseCaseImpl implements CreateReservaVacanteUseCase {

    private final ReservaVacanteRegistroService registroService;
    private final ReservaVacantePreferenceGateway preferenceGateway;

    @Override
    public ReservaVacante createReservaVacante(SolicitudReservaVacante solicitud) {
        log.debug("Processing CreateReservaVacanteUseCaseImpl.createReservaVacante: {}", solicitud);
        BigDecimal personaId = validarSolicitud(solicitud);

        ReservaVacanteRegistrada registrada = registroService.registrar(solicitud, personaId);
        try {
            preferenceGateway.createPreference(registrada.mercadoPagoContextId(), registrada.reservaVacante());
        } catch (RuntimeException e) {
            log.error("No se pudo crear la preferencia de la reserva vacante {}: {}",
                    registrada.reservaVacante().getReservaVacanteId(), e.getMessage(), e);
            marcarPreferenciaFallida(registrada.reservaVacante().getReservaVacanteId());
            throw e;
        }
        return registrada.reservaVacante();
    }

    private void marcarPreferenciaFallida(UUID reservaVacanteId) {
        try {
            registroService.marcarPreferenciaFallida(reservaVacanteId);
        } catch (RuntimeException e) {
            log.error("No se pudo marcar la reserva vacante {} como preferencia fallida: {}",
                    reservaVacanteId, e.getMessage(), e);
        }
    }

    /**
     * Valida y normaliza el documento antes de crear personas/domicilios o llamar a MercadoPago.
     * Un documento ausente o sin dígitos es un error del solicitante (400), no un 500.
     */
    private BigDecimal validarSolicitud(SolicitudReservaVacante solicitud) {
        if (solicitud == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud de reserva vacante requerida");
        }
        if (solicitud.tipoDocumento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta tipoDocumento");
        }
        if (solicitud.campanhaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta campanhaId");
        }
        String numeroDocumento = solicitud.numeroDocumento();
        if (numeroDocumento == null || numeroDocumento.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta numeroDocumento");
        }
        String soloDigitos = numeroDocumento.replaceAll("\\D+", "");
        if (soloDigitos.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "numeroDocumento debe contener al menos un dígito");
        }
        try {
            return new BigDecimal(soloDigitos);
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "numeroDocumento inválido");
        }
    }
}
