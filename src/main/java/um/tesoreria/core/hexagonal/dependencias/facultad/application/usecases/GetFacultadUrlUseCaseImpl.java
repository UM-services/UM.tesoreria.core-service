package um.tesoreria.core.hexagonal.dependencias.facultad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.application.exception.FacultadException;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadUrlUseCase;

@Component
@RequiredArgsConstructor
public class GetFacultadUrlUseCaseImpl implements GetFacultadUrlUseCase {

    private final GetFacultadByIdUseCase getFacultadByIdUseCase;

    @Override
    public String getBaseUrl(Integer facultadId) {
        if (facultadId == null) {
            throw new IllegalArgumentException("FacultadId cannot be null");
        }
        var facultad = getFacultadByIdUseCase.getById(facultadId)
                .orElseThrow(() -> new FacultadException(facultadId));
        if (facultad.getApiserver() == null || facultad.getApiserver().isEmpty()) {
            throw new IllegalArgumentException("Facultad apiserver is null or empty");
        }
        Long port = facultad.getApiport() != null ? facultad.getApiport() : 80L;
        return "http://" + facultad.getApiserver() + ":" + port;
    }
}
