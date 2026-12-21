package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.GeograficaResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.UsuarioChequeraGeografica;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.web.dto.GeograficaResumenResponse;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.web.dto.UsuarioChequeraGeograficaRequest;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.web.dto.UsuarioChequeraGeograficaResponse;

@Component
public class UsuarioChequeraGeograficaDtoMapper {

    public UsuarioChequeraGeografica toDomain(UsuarioChequeraGeograficaRequest request) {
        if (request == null) return null;
        return UsuarioChequeraGeografica.builder()
                .userId(request.getUserId())
                .geograficaId(request.getGeograficaId())
                .build();
    }

    public UsuarioChequeraGeograficaResponse toResponse(UsuarioChequeraGeografica domain) {
        if (domain == null) return null;
        return UsuarioChequeraGeograficaResponse.builder()
                .usuarioChequeraGeograficaId(domain.getUsuarioChequeraGeograficaId())
                .userId(domain.getUserId())
                .geograficaId(domain.getGeograficaId())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .geografica(toGeograficaResponse(domain.getGeografica()))
                .build();
    }

    private GeograficaResumenResponse toGeograficaResponse(GeograficaResumen geografica) {
        if (geografica == null) return null;
        return GeograficaResumenResponse.builder()
                .geograficaId(geografica.getGeograficaId())
                .nombre(geografica.getNombre())
                .sinChequera(geografica.getSinChequera())
                .build();
    }
}
