package um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.dto.LocalidadRequest;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.dto.LocalidadResponse;

@Component
public class LocalidadDtoMapper {

    public Localidad toDomain(LocalidadRequest request) {
        if (request == null) {
            return null;
        }
        return Localidad.builder()
                .uniqueId(request.getUniqueId())
                .facultadId(request.getFacultadId())
                .provinciaId(request.getProvinciaId())
                .localidadId(request.getLocalidadId())
                .nombre(request.getNombre() == null ? "" : request.getNombre())
                .build();
    }

    public LocalidadResponse toResponse(Localidad domain) {
        if (domain == null) {
            return null;
        }
        return LocalidadResponse.builder()
                .uniqueId(domain.getUniqueId())
                .facultadId(domain.getFacultadId())
                .provinciaId(domain.getProvinciaId())
                .localidadId(domain.getLocalidadId())
                .nombre(domain.getNombre())
                .build();
    }
}
