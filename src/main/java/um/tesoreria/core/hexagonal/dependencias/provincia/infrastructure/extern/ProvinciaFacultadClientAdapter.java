package um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.extern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.application.exception.ProvinciaException;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaFacultadClient;

@Component
@RequiredArgsConstructor
public class ProvinciaFacultadClientAdapter implements ProvinciaFacultadClient {

    private final RestClient restClient;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;

    @Override
    public Provincia findByUnique(Integer facultadId, Integer provinciaId) {
        String baseUrl = getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> {
                    if (facultad.getApiserver() == null || facultad.getApiserver().isEmpty()) {
                        throw new IllegalArgumentException("Facultad apiserver is null or empty");
                    }
                    Long port = facultad.getApiport() != null ? facultad.getApiport() : 80L;
                    return "http://" + facultad.getApiserver() + ":" + port;
                })
                .orElseThrow(() -> new ProvinciaException(facultadId, provinciaId));
        return restClient.get()
                .uri(baseUrl + "/provincia/unique/{facultadId}/{provinciaId}", facultadId, provinciaId)
                .retrieve()
                .body(Provincia.class);
    }
}
