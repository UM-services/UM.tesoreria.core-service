package um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.dto.ProvinciaRequest;
import um.tesoreria.core.hexagonal.dependencias.provincia.infrastructure.web.dto.ProvinciaResponse;

@Component
public class ProvinciaDtoMapper {

    public Provincia toDomain(ProvinciaRequest request) {
        if (request == null) {
            return null;
        }
        return Provincia.builder()
                .uniqueId(request.getUniqueId())
                .facultadId(request.getFacultadId())
                .provinciaId(request.getProvinciaId())
                .nombre(request.getNombre() == null ? "" : request.getNombre())
                .codigosantander(request.getCodigosantander())
                .build();
    }

    public ProvinciaResponse toResponse(Provincia domain) {
        if (domain == null) {
            return null;
        }
        return ProvinciaResponse.builder()
                .uniqueId(domain.getUniqueId())
                .facultadId(domain.getFacultadId())
                .provinciaId(domain.getProvinciaId())
                .nombre(domain.getNombre())
                .codigosantander(domain.getCodigosantander())
                .build();
    }
}
