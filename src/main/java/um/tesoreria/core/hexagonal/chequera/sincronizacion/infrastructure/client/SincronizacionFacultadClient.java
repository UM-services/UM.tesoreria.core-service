package um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto.CarreraFacultadResponse;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto.LegajoFacultadResponse;
import um.tesoreria.core.hexagonal.chequera.sincronizacion.infrastructure.client.dto.PlanFacultadResponse;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SincronizacionFacultadClient {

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

    public LegajoFacultadResponse findLegajoFacultad(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/legajo/persona/{personaId}/{documentoId}/{facultadId}",
                        personaId, documentoId, facultadId)
                .retrieve().body(LegajoFacultadResponse.class);
    }

    public PlanFacultadResponse findPlanFacultad(Integer facultadId, Integer planId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/plan/unique/{facultadId}/{planId}", facultadId, planId)
                .retrieve().body(PlanFacultadResponse.class);
    }

    public CarreraFacultadResponse findCarreraFacultad(Integer facultadId, Integer planId, Integer carreraId) {
        return restClient.get()
                .uri(baseUrl(facultadId) + "/carrera/unique/{facultadId}/{planId}/{carreraId}",
                        facultadId, planId, carreraId)
                .retrieve().body(CarreraFacultadResponse.class);
    }

    public List<PlanFacultadResponse> findAllPlanFacultad(Integer facultadId) {
        return restClient.get().uri(baseUrl(facultadId) + "/plan/").retrieve()
                .body(new ParameterizedTypeReference<List<PlanFacultadResponse>>() {});
    }

    public List<CarreraFacultadResponse> findAllCarreraFacultad(Integer facultadId) {
        return restClient.get().uri(baseUrl(facultadId) + "/carrera/").retrieve()
                .body(new ParameterizedTypeReference<List<CarreraFacultadResponse>>() {});
    }
}
