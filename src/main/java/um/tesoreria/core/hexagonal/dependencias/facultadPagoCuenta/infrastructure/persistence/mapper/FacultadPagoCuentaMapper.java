package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.domain.model.FacultadPagoCuenta;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.persistence.entity.FacultadPagoCuentaEntity;

@Component
public class FacultadPagoCuentaMapper {

    public FacultadPagoCuenta toDomain(FacultadPagoCuentaEntity entity) {
        if (entity == null) {
            return null;
        }
        return FacultadPagoCuenta.builder()
                .facultadPagoCuentaId(entity.getFacultadPagoCuentaId())
                .facultadId(entity.getFacultadId())
                .tipoPagoId(entity.getTipoPagoId())
                .cuenta(entity.getCuenta())
                .build();
    }

    public FacultadPagoCuentaEntity toEntity(FacultadPagoCuenta domain) {
        if (domain == null) {
            return null;
        }
        FacultadPagoCuentaEntity entity = new FacultadPagoCuentaEntity();
        entity.setFacultadPagoCuentaId(domain.getFacultadPagoCuentaId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoPagoId(domain.getTipoPagoId());
        entity.setCuenta(domain.getCuenta());
        return entity;
    }
}
