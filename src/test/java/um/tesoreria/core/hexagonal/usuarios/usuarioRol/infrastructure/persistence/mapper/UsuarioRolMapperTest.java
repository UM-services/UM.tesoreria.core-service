package um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.domain.model.UsuarioRol;
import um.tesoreria.core.hexagonal.usuarios.usuarioRol.infrastructure.persistence.entity.UsuarioRolEntity;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioRolMapperTest {

    private final UsuarioRolMapper mapper = new UsuarioRolMapper();

    @Test
    void toDomain_mapsScalarsOnly() {
        var entity = UsuarioRolEntity.builder().usuarioRolId(1L).userId(1L).rolId(5L).build();

        var domain = mapper.toDomain(entity);

        assertThat(domain.getUsuarioRolId()).isEqualTo(1L);
        assertThat(domain.getUserId()).isEqualTo(1L);
        assertThat(domain.getRolId()).isEqualTo(5L);
        assertThat(domain.getRol()).isNull();
    }

    @Test
    void toEntity_mapsScalars() {
        var entity = mapper.toEntity(UsuarioRol.builder().userId(1L).rolId(5L).build());

        assertThat(entity.getUserId()).isEqualTo(1L);
        assertThat(entity.getRolId()).isEqualTo(5L);
    }
}
