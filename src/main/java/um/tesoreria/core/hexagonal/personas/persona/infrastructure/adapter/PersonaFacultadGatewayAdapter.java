package um.tesoreria.core.hexagonal.personas.persona.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadUrlUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDatosPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaDomicilioPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFull;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionPago;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLegajoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPreInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaFacultadGateway;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DomicilioDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.InscripcionDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.InscripcionFullDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.InscripcionPagoDto;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaDto;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class PersonaFacultadGatewayAdapter implements PersonaFacultadGateway {

    private final RestClient restClient;
    private final GetFacultadUrlUseCase getFacultadUrlUseCase;

    @Override
    public List<PersonaInscripcionFacultad> findInscriptosByCursoSinProvisoria(Integer facultadId, Integer lectivoId,
                                                                              Integer geograficaId, Integer curso) {
        String baseUrl = getFacultadUrlUseCase.getBaseUrl(facultadId);
        List<PersonaInscripcionFacultad> response = restClient.get()
                .uri(baseUrl + "/inscripcion/cursosinprovisoria/{facultadId}/{lectivoId}/{geograficaId}/{curso}",
                        facultadId, lectivoId, geograficaId, curso)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PersonaInscripcionFacultad>>() {
                });
        return response == null ? List.of() : response;
    }

    @Override
    public PersonaInscripcionFull findInscripcionFull(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                                      Integer lectivoId) {
        String baseUrl = getFacultadUrlUseCase.getBaseUrl(facultadId);
        InscripcionFullDto response = restClient.get()
                .uri(baseUrl + "/inscripcion/full/{facultadId}/{personaId}/{documentoId}/{lectivoId}",
                        facultadId, personaId, documentoId, lectivoId)
                .retrieve()
                .body(InscripcionFullDto.class);
        return map(response);
    }

    @Override
    public PersonaLegajoFacultad findLegajoByPersona(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        String baseUrl = getFacultadUrlUseCase.getBaseUrl(facultadId);
        return restClient.get()
                .uri(baseUrl + "/legajo/persona/{personaId}/{documentoId}/{facultadId}",
                        personaId, documentoId, facultadId)
                .retrieve()
                .body(PersonaLegajoFacultad.class);
    }

    @Override
    public List<PersonaPreInscripcionFacultad> findPreInscriptos(Integer facultadId, Integer lectivoId,
                                                                 Integer geograficaId) {
        String baseUrl = getFacultadUrlUseCase.getBaseUrl(facultadId);
        List<PersonaPreInscripcionFacultad> response = restClient.get()
                .uri(baseUrl + "/preinscripcion/sede/{facultadId}/{lectivoId}/{geograficaId}",
                        facultadId, lectivoId, geograficaId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<PersonaPreInscripcionFacultad>>() {
                });
        return response == null ? List.of() : response;
    }

    private PersonaInscripcionFull map(InscripcionFullDto dto) {
        if (dto == null) {
            return null;
        }
        return PersonaInscripcionFull.builder()
                .inscripcion(map(dto.getInscripcion()))
                .inscripcionPago(map(dto.getInscripcionPago()))
                .personaPago(map(dto.getPersonaPago()))
                .domicilioPago(map(dto.getDomicilioPago()))
                .build();
    }

    private PersonaInscripcionFacultad map(InscripcionDto dto) {
        if (dto == null) {
            return null;
        }
        return PersonaInscripcionFacultad.builder()
                .facultadId(dto.getFacultadId())
                .personaId(dto.getPersonaId())
                .documentoId(dto.getDocumentoId())
                .lectivoId(dto.getLectivoId())
                .inscripcionId(dto.getInscripcionId())
                .fecha(dto.getFecha())
                .chequera(dto.getChequera())
                .matricula(dto.getMatricula())
                .factura(dto.getFactura())
                .curso(dto.getCurso())
                .planId(dto.getPlanId())
                .carreraId(dto.getCarreraId())
                .geograficaId(dto.getGeograficaId())
                .asentado(dto.getAsentado())
                .provisoria(dto.getProvisoria())
                .cohorte(dto.getCohorte())
                .remota(dto.getRemota())
                .imprimir(dto.getImprimir())
                .edad(dto.getEdad())
                .observaciones(dto.getObservaciones())
                .offsetpago(dto.getOffsetpago())
                .libre(dto.getLibre())
                .divisionId(dto.getDivisionId())
                .debematricula(dto.getDebematricula())
                .build();
    }

    private PersonaInscripcionPago map(InscripcionPagoDto dto) {
        if (dto == null) {
            return null;
        }
        return PersonaInscripcionPago.builder()
                .inscripcionPagoId(dto.getInscripcionPagoId())
                .personaId(dto.getPersonaId())
                .documentoId(dto.getDocumentoId())
                .facultadId(dto.getFacultadId())
                .lectivoId(dto.getLectivoId())
                .personaIdPagador(dto.getPersonaIdPagador())
                .documentoIdPagador(dto.getDocumentoIdPagador())
                .build();
    }

    private PersonaDatosPago map(PersonaDto dto) {
        if (dto == null) {
            return null;
        }
        return PersonaDatosPago.builder()
                .personaId(dto.getPersonaId())
                .documentoId(dto.getDocumentoId())
                .apellido(dto.getApellido())
                .nombre(dto.getNombre())
                .build();
    }

    private PersonaDomicilioPago map(DomicilioDto dto) {
        if (dto == null) {
            return null;
        }
        return PersonaDomicilioPago.builder()
                .emailPersonal(dto.getEmailPersonal())
                .emailInstitucional(dto.getEmailInstitucional())
                .build();
    }

}
