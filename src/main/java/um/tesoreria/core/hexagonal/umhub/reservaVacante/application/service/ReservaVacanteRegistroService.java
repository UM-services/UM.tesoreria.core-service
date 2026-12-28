package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.exception.ReservaVacanteException;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.CampanhaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.SolicitudReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacantePreferenceGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

/**
 * Frontera transaccional del alta de una reserva de vacante.
 *
 * <p>Persiste persona (si falta), domicilio (si falta), la reserva y el contexto de Mercado Pago
 * en una única transacción que queda commiteada al retornar. La llamada HTTP a Mercado Pago se
 * hace después, desde el caso de uso no transaccional, porque {@code tesoreria-mercadopago-service}
 * actualiza el contexto por callback y la fila tiene que ser visible.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ReservaVacanteRegistroService {

    private final ReservaVacanteRepository repository;
    private final ReservaVacanteGateway gateway;
    private final ReservaVacantePreferenceGateway preferenceGateway;

    @Transactional
    public ReservaVacanteRegistrada registrar(SolicitudReservaVacante solicitud, BigDecimal personaId) {
        PersonaReserva persona = gateway.findPersona(personaId, solicitud.tipoDocumento())
                .orElseGet(() -> gateway.savePersona(PersonaReserva.builder()
                        .personaId(personaId)
                        .documentoId(solicitud.tipoDocumento())
                        .apellido(solicitud.apellido())
                        .nombre(solicitud.nombre())
                        .build()));

        DomicilioReserva domicilio = gateway.findDomicilio(persona.getPersonaId(), persona.getDocumentoId())
                .orElseGet(() -> gateway.saveDomicilio(DomicilioReserva.builder()
                        .personaId(persona.getPersonaId())
                        .documentoId(persona.getDocumentoId())
                        .emailPersonal(solicitud.email())
                        .build()));

        CampanhaReserva campanha = gateway.findCampanha(solicitud.campanhaId())
                .orElseThrow(() -> new ReservaVacanteException(solicitud.campanhaId()));

        OffsetDateTime vencimiento = OffsetDateTime.now(ZoneOffset.ofHours(-3))
                .plusDays(60)
                .with(LocalTime.MAX);
        ReservaVacante reservaVacante = ReservaVacante.builder()
                .personaUniqueId(persona.getUniqueId())
                .campanhaId(solicitud.campanhaId())
                .estado(ReservaVacante.ESTADO_PENDIENTE)
                .importe(solicitud.importe() != null && solicitud.importe().compareTo(BigDecimal.ZERO) != 0
                        ? solicitud.importe()
                        : campanha.getValorReserva())
                .vencimiento(vencimiento)
                .build();
        reservaVacante = repository.create(reservaVacante);
        reservaVacante.setPersona(persona);
        reservaVacante.setDomicilio(domicilio);
        reservaVacante.setCampanha(campanha);

        Long mercadoPagoContextId = preferenceGateway.createContext(reservaVacante);
        return new ReservaVacanteRegistrada(reservaVacante, mercadoPagoContextId);
    }

    /**
     * Compensación tras una falla al crear la preferencia: la reserva ya está commiteada, se marca
     * como fallida para que no quede como pendiente de pago huérfana.
     */
    @Transactional
    public void marcarPreferenciaFallida(UUID reservaVacanteId) {
        repository.findByReservaVacanteId(reservaVacanteId).ifPresent(reserva -> {
            reserva.setEstado(ReservaVacante.ESTADO_PREFERENCIA_FALLIDA);
            repository.update(reserva, reservaVacanteId);
            log.warn("Reserva vacante {} marcada como {} porque falló la creación de la preferencia",
                    reservaVacanteId, ReservaVacante.ESTADO_PREFERENCIA_FALLIDA);
        });
    }
}
