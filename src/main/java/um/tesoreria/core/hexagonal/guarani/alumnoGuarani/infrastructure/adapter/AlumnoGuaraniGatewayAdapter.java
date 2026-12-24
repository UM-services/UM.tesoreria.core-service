package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesDomicilio;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesPersona;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.ports.out.AlumnoGuaraniGateway;
import um.tesoreria.core.hexagonal.personas.documento.domain.ports.in.GetDocumentoByGuaraniTipoDocumentoUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.CreateDomicilioUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.SavePersonaUseCase;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AlumnoGuaraniGatewayAdapter implements AlumnoGuaraniGateway {

    private final GetDocumentoByGuaraniTipoDocumentoUseCase getDocumentoByGuaraniTipoDocumentoUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final SavePersonaUseCase savePersonaUseCase;
    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    private final CreateDomicilioUseCase createDomicilioUseCase;

    @Override
    public Integer findDocumentoIdByGuaraniTipoDocumento(Integer guaraniTipoDocumento) {
        return getDocumentoByGuaraniTipoDocumentoUseCase
                .getDocumentoByGuaraniTipoDocumento(guaraniTipoDocumento)
                .map(documento -> documento.getDocumentoId())
                .orElse(null);
    }

    @Override
    public Optional<PersonalesPersona> findPersonaByUnique(BigDecimal personaId, Integer documentoId) {
        return getPersonaByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .map(persona -> PersonalesPersona.builder()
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
    public PersonalesPersona savePersona(PersonalesPersona persona) {
        var saved = savePersonaUseCase.create(new SavePersonaUseCase.PersonaSaveRequest(
                persona.getUniqueId(),
                persona.getPersonaId(),
                persona.getDocumentoId(),
                persona.getApellido(),
                persona.getNombre(),
                persona.getSexo(),
                persona.getPrimero(),
                persona.getCuit(),
                persona.getCbu(),
                persona.getPassword(),
                persona.getHpum(),
                persona.getNumeroPrefijo(),
                persona.getNumeroPosfijo(),
                persona.getGuaraniPersona()));
        if (saved == null) {
            return null;
        }
        return PersonalesPersona.builder()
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
    public Optional<PersonalesDomicilio> findDomicilioByUnique(BigDecimal personaId, Integer documentoId) {
        return getDomicilioByUniqueUseCase.findOptionalByUnique(personaId, documentoId)
                .map(domicilio -> PersonalesDomicilio.builder()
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
    public PersonalesDomicilio saveDomicilio(PersonalesDomicilio domicilio) {
        var saved = createDomicilioUseCase.createDomicilio(new CreateDomicilioUseCase.DomicilioSaveRequest(
                domicilio.getDomicilioId(),
                domicilio.getPersonaId(),
                domicilio.getDocumentoId(),
                domicilio.getFecha(),
                domicilio.getCalle(),
                domicilio.getPuerta(),
                domicilio.getPiso(),
                domicilio.getDpto(),
                domicilio.getTelefono(),
                domicilio.getMovil(),
                domicilio.getObservaciones(),
                domicilio.getCodigoPostal(),
                domicilio.getFacultadId(),
                domicilio.getProvinciaId(),
                domicilio.getLocalidadId(),
                domicilio.getEmailPersonal(),
                domicilio.getEmailInstitucional(),
                domicilio.getLaboral(),
                domicilio.getEmailPagador()));
        if (saved == null) {
            return null;
        }
        return PersonalesDomicilio.builder()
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

}
