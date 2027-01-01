package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.web.dto.FacultadPagoCuentaResponse;

@Component
public class FacultadPagoCuentaDtoMapper {

    public FacultadPagoCuentaResponse toResponse(FacultadPagoCuenta domain) {
        if (domain == null) {
            return null;
        }
        return FacultadPagoCuentaResponse.builder()
                .facultadPagoCuentaId(domain.getFacultadPagoCuentaId())
                .facultadId(domain.getFacultadId())
                .tipoPagoId(domain.getTipoPagoId())
                .cuenta(domain.getCuenta())
                .build();
    }
}
