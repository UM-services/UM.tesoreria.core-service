package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.ClaseChequeraResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.UsuarioChequeraClaseChequera;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.web.dto.ClaseChequeraResumenResponse;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.web.dto.UsuarioChequeraClaseChequeraRequest;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.web.dto.UsuarioChequeraClaseChequeraResponse;

@Component
public class UsuarioChequeraClaseChequeraDtoMapper {

    public UsuarioChequeraClaseChequera toDomain(UsuarioChequeraClaseChequeraRequest request) {
        if (request == null) return null;
        return UsuarioChequeraClaseChequera.builder()
                .userId(request.getUserId())
                .claseChequeraId(request.getClaseChequeraId())
                .build();
    }

    public UsuarioChequeraClaseChequeraResponse toResponse(UsuarioChequeraClaseChequera domain) {
        if (domain == null) return null;
        return UsuarioChequeraClaseChequeraResponse.builder()
                .usuarioChequeraClaseChequeraId(domain.getUsuarioChequeraClaseChequeraId())
                .userId(domain.getUserId())
                .claseChequeraId(domain.getClaseChequeraId())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .claseChequera(toClaseChequeraResponse(domain.getClaseChequera()))
                .build();
    }

    private ClaseChequeraResumenResponse toClaseChequeraResponse(ClaseChequeraResumen claseChequera) {
        if (claseChequera == null) return null;
        return ClaseChequeraResumenResponse.builder()
                .claseChequeraId(claseChequera.getClaseChequeraId())
                .nombre(claseChequera.getNombre())
                .preuniversitario(claseChequera.getPreuniversitario())
                .grado(claseChequera.getGrado())
                .posgrado(claseChequera.getPosgrado())
                .curso(claseChequera.getCurso())
                .secundario(claseChequera.getSecundario())
                .titulo(claseChequera.getTitulo())
                .tramite(claseChequera.getTramite())
                .build();
    }
}
