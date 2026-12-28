package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.InfoLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.entity.InfoLdapEntity;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.persistence.entity.UsuarioLdapEntity;

@Component
public class LdapMapper {

    public UsuarioLdap toDomain(UsuarioLdapEntity entity) {
        return UsuarioLdap.builder().usuarioId(entity.getUsuarioId()).documento(entity.getDocumento())
                .evento(entity.getEvento()).estado(entity.getEstado()).facultad(entity.getFacultad()).build();
    }

    public UsuarioLdapEntity toEntity(UsuarioLdap domain) {
        return UsuarioLdapEntity.builder().usuarioId(domain.getUsuarioId())
                .documento(domain.getDocumento() == null ? java.math.BigDecimal.ZERO : domain.getDocumento())
                .evento(domain.getEvento() == null ? "" : domain.getEvento())
                .estado(domain.getEstado() == null ? "" : domain.getEstado())
                .facultad(domain.getFacultad() == null ? "" : domain.getFacultad()).build();
    }

    public InfoLdap toDomain(InfoLdapEntity entity) {
        return InfoLdap.builder().personaId(entity.getPersonaId()).dominio(entity.getDominio())
                .emailInstitucional(entity.getEmailInstitucional()).apellido(entity.getApellido())
                .nombre(entity.getNombre()).build();
    }

}
