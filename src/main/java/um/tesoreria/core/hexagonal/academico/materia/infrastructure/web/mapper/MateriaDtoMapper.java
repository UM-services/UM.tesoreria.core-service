package um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.infrastructure.web.dto.MateriaResponse;

@Component
public class MateriaDtoMapper {

    public MateriaResponse toResponse(Materia domain) {
        if (domain == null) {
            return null;
        }
        return MateriaResponse.builder()
                .uniqueId(domain.getUniqueId())
                .facultadId(domain.getFacultadId())
                .planId(domain.getPlanId())
                .materiaId(domain.getMateriaId())
                .nombre(domain.getNombre())
                .optativa(domain.getOptativa())
                .virtual(domain.getVirtual())
                .dias(domain.getDias())
                .periodoId(domain.getPeriodoId())
                .especial(domain.getEspecial())
                .taller(domain.getTaller())
                .materiaIdReal(domain.getMateriaIdReal())
                .curso(domain.getCurso())
                .build();
    }
}
