package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.persistence.entity.CarreraEntity;

@Component
public class CarreraMapper {

    public Carrera toDomain(CarreraEntity entity) {
        if (entity == null) return null;
        return Carrera.builder()
                .uniqueId(entity.getUniqueId())
                .facultadId(entity.getFacultadId())
                .planId(entity.getPlanId())
                .carreraId(entity.getCarreraId())
                .nombre(entity.getNombre())
                .iniciales(entity.getIniciales())
                .titulo(entity.getTitulo())
                .trabajofinal(entity.getTrabajofinal())
                .resolucion(entity.getResolucion())
                .chequeraunica(entity.getChequeraunica())
                .bloqueId(entity.getBloqueId())
                .obligatorias(entity.getObligatorias())
                .optativas(entity.getOptativas())
                .vigente(entity.getVigente())
                .build();
    }

    public CarreraEntity toEntity(Carrera domain) {
        if (domain == null) return null;
        CarreraEntity entity = new CarreraEntity();
        entity.setUniqueId(domain.getUniqueId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setPlanId(domain.getPlanId());
        entity.setCarreraId(domain.getCarreraId());
        entity.setNombre(domain.getNombre());
        entity.setIniciales(domain.getIniciales());
        entity.setTitulo(domain.getTitulo());
        entity.setTrabajofinal(domain.getTrabajofinal());
        entity.setResolucion(domain.getResolucion());
        entity.setChequeraunica(domain.getChequeraunica());
        entity.setBloqueId(domain.getBloqueId());
        entity.setObligatorias(domain.getObligatorias());
        entity.setOptativas(domain.getOptativas());
        entity.setVigente(domain.getVigente());
        return entity;
    }
}
