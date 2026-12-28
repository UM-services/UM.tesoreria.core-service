package um.tesoreria.core.hexagonal.sheet.infrastructure.client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.BajaFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.CarreraFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.InscripcionFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.InscriptoCursoResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.LegajoKeyFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PersonaKeyFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PlanFacultadResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreTurnoResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreunivCarreraResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreunivMatricResumenResponse;
import um.tesoreria.core.hexagonal.sheet.infrastructure.client.dto.SheetFacultadResponses.PreunivResumenResponse;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SheetFacultadClient {

    private final RestClient restClient;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;

    private String baseUrl(Integer facultadId) {
        if (facultadId == null) {
            throw new IllegalArgumentException("FacultadId cannot be null");
        }
        return getFacultadByIdUseCase.getById(facultadId).map(f -> {
            if (f.getApiserver() == null || f.getApiserver().isEmpty()) {
                throw new IllegalArgumentException("Facultad apiserver is null or empty");
            }
            long port = f.getApiport() != null ? f.getApiport() : 80L;
            return "http://" + f.getApiserver() + ":" + port;
        }).orElseThrow(() -> new IllegalStateException("Cannot find Facultad " + facultadId));
    }

    public BajaFacultadResponse findBajaFacultad(Integer facultadId, BigDecimal personaId,
                                                 Integer documentoId, Integer lectivoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/baja/unique/{facultadId}/{personaId}/{documentoId}/{lectivoId}",
                        facultadId, personaId, documentoId, lectivoId)
                .retrieve().body(BajaFacultadResponse.class);
    }

    public List<PreTurnoResponse> findPreTurnos(Integer facultadId, Integer lectivoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/preturno/lectivo/{facultadId}/{lectivoId}",
                        facultadId, lectivoId)
                .retrieve().body(new ParameterizedTypeReference<List<PreTurnoResponse>>() {});
    }

    public List<InscriptoCursoResponse> findInscriptosCurso(Integer facultadId, Integer lectivoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/inscriptocurso/curso/{facultadId}/{lectivoId}",
                        facultadId, lectivoId)
                .retrieve().body(new ParameterizedTypeReference<List<InscriptoCursoResponse>>() {});
    }

    public List<LegajoKeyFacultadResponse> findLegajosFacultad(Integer facultadId, List<String> keys) {
        return restClient.post()
                .uri(baseUrl(facultadId) + "/legajokey/unifieds/{facultadId}", facultadId)
                .contentType(MediaType.APPLICATION_JSON).body(keys).retrieve()
                .body(new ParameterizedTypeReference<List<LegajoKeyFacultadResponse>>() {});
    }

    public List<PersonaKeyFacultadResponse> findPersonasFacultad(Integer facultadId, List<String> keys) {
        return restClient.post()
                .uri(baseUrl(facultadId) + "/personakey/unifieds")
                .contentType(MediaType.APPLICATION_JSON).body(keys).retrieve()
                .body(new ParameterizedTypeReference<List<PersonaKeyFacultadResponse>>() {});
    }

    public List<PreunivCarreraResponse> findPreunivCarrerasByCarrera(Integer facultadId, Integer lectivoId,
                                                                    Integer geograficaId, Integer turnoId,
                                                                    Integer planId, Integer carreraId) {
        return restClient.get()
                .uri(baseUrl(facultadId)
                                + "/preunivcarrera/carrera/{facultadId}/{lectivoId}/{geograficaId}/{turnoId}/{planId}/{carreraId}",
                        facultadId, lectivoId, geograficaId, turnoId, planId, carreraId)
                .retrieve().body(new ParameterizedTypeReference<List<PreunivCarreraResponse>>() {});
    }

    public List<PreunivCarreraResponse> findPreunivCarrerasByLectivo(Integer facultadId, Integer lectivoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/preunivcarrera/lectivo/{facultadId}/{lectivoId}",
                        facultadId, lectivoId)
                .retrieve().body(new ParameterizedTypeReference<List<PreunivCarreraResponse>>() {});
    }

    public List<PreunivMatricResumenResponse> findPreunivMatricResumen(Integer facultadId, Integer lectivoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/preunivmatricresumen/lectivo/{facultadId}/{lectivoId}",
                        facultadId, lectivoId)
                .retrieve().body(new ParameterizedTypeReference<List<PreunivMatricResumenResponse>>() {});
    }

    public List<PreunivResumenResponse> findPreunivResumen(Integer facultadId, Integer lectivoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/preunivresumen/lectivo/{facultadId}/{lectivoId}",
                        facultadId, lectivoId)
                .retrieve().body(new ParameterizedTypeReference<List<PreunivResumenResponse>>() {});
    }

    public List<InscripcionFacultadResponse> findInscripciones(Integer facultadId, Integer lectivoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/inscripcion/lectivo/{facultadId}/{lectivoId}",
                        facultadId, lectivoId)
                .retrieve().body(new ParameterizedTypeReference<List<InscripcionFacultadResponse>>() {});
    }

    public List<PlanFacultadResponse> findPlanes(Integer facultadId) {
        return restClient.get().uri(baseUrl(facultadId) + "/plan/").retrieve()
                .body(new ParameterizedTypeReference<List<PlanFacultadResponse>>() {});
    }

    public List<CarreraFacultadResponse> findCarreras(Integer facultadId) {
        return restClient.get().uri(baseUrl(facultadId) + "/carrera/").retrieve()
                .body(new ParameterizedTypeReference<List<CarreraFacultadResponse>>() {});
    }
}
