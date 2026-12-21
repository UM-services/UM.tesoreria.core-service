package um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.extern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.application.exception.LocalidadException;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadFacultadClient;

@Component
@RequiredArgsConstructor
public class LocalidadFacultadClientAdapter implements LocalidadFacultadClient {

    private final RestClient restClient;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;

    @Override
    public Localidad findByUnique(Integer facultadId, Integer provinciaId, Integer localidadId) {
        String baseUrl = getFacultadByIdUseCase.getById(facultadId)
                .map(facultad -> {
                    if (facultad.getApiserver() == null || facultad.getApiserver().isEmpty()) {
                        throw new IllegalArgumentException("Facultad apiserver is null or empty");
                    }
                    Long port = facultad.getApiport() != null ? facultad.getApiport() : 80L;
                    return "http://" + facultad.getApiserver() + ":" + port;
                })
                .orElseThrow(() -> new LocalidadException(facultadId, provinciaId, localidadId));
        return restClient.get()
                .uri(baseUrl + "/localidad/unique/{facultadId}/{provinciaId}/{localidadId}",
                        facultadId, provinciaId, localidadId)
                .retrieve()
                .body(Localidad.class);
    }
}
