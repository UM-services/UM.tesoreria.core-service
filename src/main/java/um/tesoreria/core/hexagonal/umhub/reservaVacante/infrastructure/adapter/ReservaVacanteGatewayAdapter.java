package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.mercadoPagoContext.domain.ports.in.FindActiveByReservaVacanteIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CreateDomicilioReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.CreatePersonaReservaVacanteUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.umhub.campanha.domain.ports.in.GetCampanhaByIdUseCase;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.CampanhaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteGateway;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ReservaVacanteGatewayAdapter implements ReservaVacanteGateway {

    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final GetPersonaByUniqueIdUseCase getPersonaByUniqueIdUseCase;
    private final CreatePersonaReservaVacanteUseCase createPersonaReservaVacanteUseCase;
    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    private final CreateDomicilioReservaVacanteUseCase createDomicilioReservaVacanteUseCase;
    private final GetCampanhaByIdUseCase getCampanhaByIdUseCase;
    private final FindActiveByReservaVacanteIdUseCase findActiveByReservaVacanteIdUseCase;

    @Override
    public Optional<PersonaReserva> findPersona(BigDecimal personaId, Integer documentoId) {
        return getPersonaByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .map(persona -> PersonaReserva.builder()
                        .uniqueId(persona.getUniqueId())
                        .personaId(persona.getPersonaId())
                        .documentoId(persona.getDocumentoId())
                        .apellido(persona.getApellido())
                        .nombre(persona.getNombre())
                        .sexo(persona.getSexo())
                        .primero(persona.getPrimero())
                        .cuit(persona.getCuit())
                        .cbu(persona.getCbu())
                        .password(persona.getPassword())
                        .hpum(persona.getHpum())
                        .numeroPrefijo(persona.getNumeroPrefijo())
                        .numeroPosfijo(persona.getNumeroPosfijo())
                        .guaraniPersona(persona.getGuaraniPersona())
                        .build());
    }

    @Override
    public PersonaReserva savePersona(PersonaReserva persona) {
        var saved = createPersonaReservaVacanteUseCase.create(new CreatePersonaReservaVacanteUseCase.Request(
                persona.getPersonaId(), persona.getDocumentoId(), persona.getApellido(), persona.getNombre()));
        return PersonaReserva.builder()
                .uniqueId(saved.getUniqueId())
                .personaId(saved.getPersonaId())
                .documentoId(saved.getDocumentoId())
                .apellido(saved.getApellido())
                .nombre(saved.getNombre())
                .sexo(saved.getSexo())
                .primero(saved.getPrimero())
                .cuit(saved.getCuit())
                .cbu(saved.getCbu())
                .password(saved.getPassword())
                .hpum(saved.getHpum())
                .numeroPrefijo(saved.getNumeroPrefijo())
                .numeroPosfijo(saved.getNumeroPosfijo())
                .guaraniPersona(saved.getGuaraniPersona())
                .build();
    }

    @Override
    public Optional<DomicilioReserva> findDomicilio(BigDecimal personaId, Integer documentoId) {
        return getDomicilioByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .map(domicilio -> DomicilioReserva.builder()
                        .domicilioId(domicilio.getDomicilioId())
                        .personaId(domicilio.getPersonaId())
                        .documentoId(domicilio.getDocumentoId())
                        .fecha(domicilio.getFecha())
                        .calle(domicilio.getCalle())
                        .puerta(domicilio.getPuerta())
                        .piso(domicilio.getPiso())
                        .dpto(domicilio.getDpto())
                        .telefono(domicilio.getTelefono())
                        .movil(domicilio.getMovil())
                        .observaciones(domicilio.getObservaciones())
                        .codigoPostal(domicilio.getCodigoPostal())
                        .facultadId(domicilio.getFacultadId())
                        .provinciaId(domicilio.getProvinciaId())
                        .localidadId(domicilio.getLocalidadId())
                        .emailPersonal(domicilio.getEmailPersonal())
                        .emailInstitucional(domicilio.getEmailInstitucional())
                        .laboral(domicilio.getLaboral())
                        .emailPagador(domicilio.getEmailPagador())
                        .build());
    }

    @Override
    public DomicilioReserva saveDomicilio(DomicilioReserva domicilio) {
        var saved = createDomicilioReservaVacanteUseCase.create(new CreateDomicilioReservaVacanteUseCase.Request(
                domicilio.getPersonaId(), domicilio.getDocumentoId(), domicilio.getEmailPersonal()));
        return DomicilioReserva.builder()
                .domicilioId(saved.getDomicilioId())
                .personaId(saved.getPersonaId())
                .documentoId(saved.getDocumentoId())
                .fecha(saved.getFecha())
                .calle(saved.getCalle())
                .puerta(saved.getPuerta())
                .piso(saved.getPiso())
                .dpto(saved.getDpto())
                .telefono(saved.getTelefono())
                .movil(saved.getMovil())
                .observaciones(saved.getObservaciones())
                .codigoPostal(saved.getCodigoPostal())
                .facultadId(saved.getFacultadId())
                .provinciaId(saved.getProvinciaId())
                .localidadId(saved.getLocalidadId())
                .emailPersonal(saved.getEmailPersonal())
                .emailInstitucional(saved.getEmailInstitucional())
                .laboral(saved.getLaboral())
                .emailPagador(saved.getEmailPagador())
                .build();
    }

    @Override
    public Optional<CampanhaReserva> findCampanha(UUID campanhaId) {
        return getCampanhaByIdUseCase.getCampanhaById(campanhaId)
                .map(campanha -> CampanhaReserva.builder()
                        .campanhaId(campanha.getCampanhaId())
                        .nombre(campanha.getNombre())
                        .activa(campanha.getActiva())
                        .valorReserva(campanha.getValorReserva())
                        .created(campanha.getCreated())
                        .build());
    }

    @Override
    public PersonaReserva findPersonaByUniqueId(Long uniqueId) {
        var persona = getPersonaByUniqueIdUseCase.findByUniqueId(uniqueId);
        return PersonaReserva.builder()
                .uniqueId(persona.getUniqueId())
                .personaId(persona.getPersonaId())
                .documentoId(persona.getDocumentoId())
                .apellido(persona.getApellido())
                .nombre(persona.getNombre())
                .sexo(persona.getSexo())
                .primero(persona.getPrimero())
                .cuit(persona.getCuit())
                .cbu(persona.getCbu())
                .password(persona.getPassword())
                .hpum(persona.getHpum())
                .numeroPrefijo(persona.getNumeroPrefijo())
                .numeroPosfijo(persona.getNumeroPosfijo())
                .guaraniPersona(persona.getGuaraniPersona())
                .build();
    }

    @Override
    public DomicilioReserva findDomicilioByUnique(BigDecimal personaId, Integer documentoId) {
        var domicilio = getDomicilioByUniqueUseCase.getDomicilioByUnique(personaId, documentoId);
        return DomicilioReserva.builder()
                .domicilioId(domicilio.getDomicilioId())
                .personaId(domicilio.getPersonaId())
                .documentoId(domicilio.getDocumentoId())
                .fecha(domicilio.getFecha())
                .calle(domicilio.getCalle())
                .puerta(domicilio.getPuerta())
                .piso(domicilio.getPiso())
                .dpto(domicilio.getDpto())
                .telefono(domicilio.getTelefono())
                .movil(domicilio.getMovil())
                .observaciones(domicilio.getObservaciones())
                .codigoPostal(domicilio.getCodigoPostal())
                .facultadId(domicilio.getFacultadId())
                .provinciaId(domicilio.getProvinciaId())
                .localidadId(domicilio.getLocalidadId())
                .emailPersonal(domicilio.getEmailPersonal())
                .emailInstitucional(domicilio.getEmailInstitucional())
                .laboral(domicilio.getLaboral())
                .emailPagador(domicilio.getEmailPagador())
                .build();
    }

    @Override
    public String findInitPoint(UUID reservaVacanteId) {
        var context = findActiveByReservaVacanteIdUseCase.findActiveByReservaVacanteId(reservaVacanteId);
        return context.getInitPoint();
    }
}
