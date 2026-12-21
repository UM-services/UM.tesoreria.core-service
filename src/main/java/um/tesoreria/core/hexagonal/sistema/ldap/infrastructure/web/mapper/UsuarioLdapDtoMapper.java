package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.dto.UsuarioLdapRequest;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.dto.UsuarioLdapResponse;

@Component
public class UsuarioLdapDtoMapper {

    public UsuarioLdap toDomain(UsuarioLdapRequest request) {
        return UsuarioLdap.builder().usuarioId(request.usuarioId()).documento(request.documento())
                .evento(request.evento()).estado(request.estado()).facultad(request.facultad()).build();
    }

    public UsuarioLdapResponse toResponse(UsuarioLdap domain) {
        return new UsuarioLdapResponse(domain.getUsuarioId(), domain.getDocumento(), domain.getEvento(),
                domain.getEstado(), domain.getFacultad());
    }

}
