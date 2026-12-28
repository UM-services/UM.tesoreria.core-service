package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadesFiltradasUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.DomicilioFacultad;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.out.DomicilioFacultadGateway;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DomicilioFacultadGatewayAdapter implements DomicilioFacultadGateway {

    private final GetFacultadesFiltradasUseCase getFacultadesFiltradasUseCase;

    @Override
    public List<DomicilioFacultad> findFacultades() {
        return getFacultadesFiltradasUseCase.getFacultadesFiltradas().stream()
                .map(facultad -> new DomicilioFacultad(facultad.getFacultadId(), facultad.getApiserver()))
                .toList();
    }

}
