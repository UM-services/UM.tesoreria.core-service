package um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.infrastructure.web.dto.CarreraResponse;

@Component
public class CarreraDtoMapper {

    public CarreraResponse toResponse(Carrera domain) {
        if (domain == null) return null;
        return CarreraResponse.builder()
                .uniqueId(domain.getUniqueId())
                .facultadId(domain.getFacultadId())
                .planId(domain.getPlanId())
                .carreraId(domain.getCarreraId())
                .nombre(domain.getNombre())
                .iniciales(domain.getIniciales())
                .titulo(domain.getTitulo())
                .trabajofinal(domain.getTrabajofinal())
                .resolucion(domain.getResolucion())
                .chequeraunica(domain.getChequeraunica())
                .bloqueId(domain.getBloqueId())
                .obligatorias(domain.getObligatorias())
                .optativas(domain.getOptativas())
                .vigente(domain.getVigente())
                .build();
    }
}
