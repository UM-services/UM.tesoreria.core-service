package um.tesoreria.core.hexagonal.academico.materia.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.persistence.entity.MateriaEntity;

@Component
public class MateriaMapper {

    public Materia toDomain(MateriaEntity entity) {
        if (entity == null) {
            return null;
        }
        return Materia.builder()
                .uniqueId(entity.getUniqueId())
                .facultadId(entity.getFacultadId())
                .planId(entity.getPlanId())
                .materiaId(entity.getMateriaId())
                .nombre(entity.getNombre())
                .optativa(entity.getOptativa())
                .virtual(entity.getVirtual())
                .dias(entity.getDias())
                .periodoId(entity.getPeriodoId())
                .especial(entity.getEspecial())
                .taller(entity.getTaller())
                .materiaIdReal(entity.getMateriaIdReal())
                .curso(entity.getCurso())
                .build();
    }

    public MateriaEntity toEntity(Materia domain) {
        if (domain == null) {
            return null;
        }
        MateriaEntity entity = new MateriaEntity();
        entity.setUniqueId(domain.getUniqueId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setPlanId(domain.getPlanId());
        entity.setMateriaId(domain.getMateriaId());
        entity.setNombre(domain.getNombre());
        entity.setOptativa(domain.getOptativa());
        entity.setVirtual(domain.getVirtual());
        entity.setDias(domain.getDias());
        entity.setPeriodoId(domain.getPeriodoId());
        entity.setEspecial(domain.getEspecial());
        entity.setTaller(domain.getTaller());
        entity.setMateriaIdReal(domain.getMateriaIdReal());
        entity.setCurso(domain.getCurso());
        return entity;
    }
}
