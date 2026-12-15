package um.tesoreria.core.hexagonal.umhub.reservaVacante.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.client.tesoreria.mercadopago.PreferenceVacanteClient;
import um.tesoreria.core.hexagonal.personas.persona.application.exception.PersonaException;
import um.tesoreria.core.hexagonal.personas.domicilio.application.exception.DomicilioException;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SavePersonaUseCase;
import um.tesoreria.core.hexagonal.umhub.campanha.application.service.CampanhaService;
import um.tesoreria.core.hexagonal.umhub.campanha.domain.model.Campanha;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.application.exception.ReservaVacanteException;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.in.CreateReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteRepository;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.web.dto.ReservaVacanteRequest;
import um.tesoreria.core.service.facade.MercadoPagoCoreService;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Component
@Slf4j
@RequiredArgsConstructor
public class CreateReservaVacanteUseCaseImpl implements CreateReservaVacanteUseCase {

    private final ReservaVacanteRepository repository;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final SavePersonaUseCase savePersonaUseCase;
    private final DomicilioService domicilioService;
    private final CampanhaService campanhaService;
    private final MercadoPagoCoreService mercadoPagoCoreService;
    private final PreferenceVacanteClient preferenceVacanteClient;

    @Override
    @Transactional
    public ReservaVacante createReservaVacante(ReservaVacanteRequest reservaVacanteRequest) {
        log.debug("\n\nProcessing CreateReservaVacanteUseCaseImpl.createReservaVacante\n\n");
        BigDecimal personaId = validarSolicitud(reservaVacanteRequest);
        log.debug("ReservaVacanteRequest : {}", reservaVacanteRequest.jsonify());
        // Verificar persona
        Persona persona;
        try {
            persona = getPersonaByUniqueUseCase.findByUnique(personaId, reservaVacanteRequest.getTipoDocumento());
        } catch (PersonaException e) {
            persona = Persona.builder()
                    .personaId(personaId)
                    .documentoId(reservaVacanteRequest.getTipoDocumento())
                    .apellido(reservaVacanteRequest.getApellido())
                    .nombre(reservaVacanteRequest.getNombre())
                    .cbu("")
                    .cuit("")
                    .hpum((byte) 0)
                    .primero((byte) 0)
                    .sexo("")
                    .build();
            persona = savePersonaUseCase.create(persona);
        }
        log.debug("Persona -> {}", persona.jsonify());
        // Verificar domicilio
        Domicilio domicilio;
        try {
            domicilio = domicilioService.findByUnique(persona.getPersonaId(), persona.getDocumentoId());
        } catch (DomicilioException e) {
            domicilio = Domicilio.builder()
                    .personaId(persona.getPersonaId())
                    .documentoId(persona.getDocumentoId())
                    .fecha(OffsetDateTime.now())
                    .emailPersonal(reservaVacanteRequest.getEmail())
                    .emailInstitucional("")
                    .calle("")
                    .puerta("")
                    .codigoPostal("")
                    .piso("")
                    .dpto("")
                    .laboral("")
                    .telefono("")
                    .movil("")
                    .observaciones("")
                    .build();
            domicilio = domicilioService.create(domicilio);
        }
        log.debug("Domicilio -> {}", domicilio.jsonify());
        // Obtener campanha para importe
        Campanha campanha = campanhaService.getCampanhaById(reservaVacanteRequest.getCampanhaId())
                .orElseThrow(() -> new ReservaVacanteException(reservaVacanteRequest.getCampanhaId()));
        // Crea reservaVacante
        OffsetDateTime vencimiento = OffsetDateTime.now(ZoneOffset.ofHours(-3))
                .plusDays(60)
                .with(LocalTime.MAX);
        ReservaVacante reservaVacante = ReservaVacante.builder()
                .personaUniqueId(persona.getUniqueId())
                .campanhaId(reservaVacanteRequest.getCampanhaId())
                .estado("pendiente")
                .importe(reservaVacanteRequest.getImporte() != null && reservaVacanteRequest.getImporte().compareTo(BigDecimal.ZERO) != 0 ? reservaVacanteRequest.getImporte() : campanha.getValorReserva())
                .vencimiento(vencimiento)
                .build();
        reservaVacante = repository.create(reservaVacante);
        reservaVacante.setPersona(persona);
        reservaVacante.setDomicilio(domicilio);
        reservaVacante.setCampanha(campanha);
        log.debug("ReservaVacante -> {}", reservaVacante.jsonify());
        var umPreferenceMPDto = mercadoPagoCoreService.createContextVacante(reservaVacante);
        preferenceVacanteClient.createPreference(umPreferenceMPDto);
        return reservaVacante;
    }

    /**
     * Valida y normaliza el documento antes de crear personas/domicilios o llamar a MercadoPago.
     * Un documento ausente o sin dígitos es un error del solicitante (400), no un 500.
     */
    private BigDecimal validarSolicitud(ReservaVacanteRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Solicitud de reserva vacante requerida");
        }
        if (request.getTipoDocumento() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta tipoDocumento");
        }
        if (request.getCampanhaId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta campanhaId");
        }
        String numeroDocumento = request.getNumeroDocumento();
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
