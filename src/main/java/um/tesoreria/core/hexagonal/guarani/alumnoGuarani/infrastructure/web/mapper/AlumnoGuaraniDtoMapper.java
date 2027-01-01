package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.mapper;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.AlumnoGuarani;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesDomicilio;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesPersona;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesResultado;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PreuniversitarioSolicitud;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.dto.AlumnoGuaraniRequest;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.dto.PersonalesDomicilioResponse;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.dto.PersonalesPersonaResponse;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.dto.PersonalesResponse;

@Component
@Slf4j
public class AlumnoGuaraniDtoMapper {

    public AlumnoGuarani toDomain(AlumnoGuaraniRequest request) {
        log.debug("\n\nProcessing AlumnoGuaraniDtoMapper.toDomain\n\n");
        if (request == null) {
            return null;
        }
        return AlumnoGuarani.builder()
                .alumno(request.getAlumno())
                .legajo(request.getLegajo())
                .persona(request.getPersona())
                .propuesta(request.getPropuesta())
                .planVersion(request.getPlanVersion())
                .ubicacion(request.getUbicacion())
                .modalidad(request.getModalidad())
                .division(request.getDivision())
                .anioCursada(request.getAnioCursada())
                .cantidadReadmisiones(request.getCantidadReadmisiones())
                .regular(request.getRegular())
                .calidad(request.getCalidad())
                .coeficiente(request.getCoeficiente())
                .personaRel(request.getPersonaRel())
                .propuestaRel(request.getPropuestaRel())
                .ubicacionRel(request.getUbicacionRel())
                .build();
    }

    public PreuniversitarioSolicitud toPreuniversitarioSolicitud(PersonalesResponse request) {
        return new PreuniversitarioSolicitud(
                request.getAlumnoGuarani(),
                request.getPropuestaGuarani().getResponsablesAcademicas().getFirst().getResponsableAcademica(),
                request.getPersona().getPersonaId(),
                request.getPersona().getDocumentoId());
    }

    public PersonalesResponse toPersonalesResponse(PersonalesResultado resultado, AlumnoGuarani alumnoGuarani) {
        log.debug("\n\nProcessing AlumnoGuaraniDtoMapper.toPersonalesResponse\n\n");
        if (resultado == null) {
            return null;
        }
        return PersonalesResponse.builder()
                .result(resultado.getResult())
                .persona(toPersonaResponse(resultado.getPersona()))
                .domicilio(toDomicilioResponse(resultado.getDomicilio()))
                .alumnoGuarani(alumnoGuarani)
                .build();
    }

    private PersonalesPersonaResponse toPersonaResponse(PersonalesPersona persona) {
        if (persona == null) {
            return null;
        }
        return PersonalesPersonaResponse.builder()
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

    private PersonalesDomicilioResponse toDomicilioResponse(PersonalesDomicilio domicilio) {
        if (domicilio == null) {
            return null;
        }
        return PersonalesDomicilioResponse.builder()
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

}
