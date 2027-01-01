package um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.domain.model.UsuarioPermiso;
import um.tesoreria.core.hexagonal.usuarios.usuarioPermiso.infrastructure.persistence.entity.UsuarioPermisoEntity;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioPermisoMapperTest {

    private final UsuarioPermisoMapper mapper = new UsuarioPermisoMapper();

    @Test
    void toDomain_mapsScalarsOnly() {
        var entity = UsuarioPermisoEntity.builder()
                .usuarioPermisoId(1L).userId(1L).permisoId(10L).otorgado((byte) 0).build();

        var domain = mapper.toDomain(entity);

        assertThat(domain.getOtorgado()).isEqualTo((byte) 0);
        assertThat(domain.getPermiso()).isNull();
    }

    @Test
    void toEntity_mapsScalars() {
        var entity = mapper.toEntity(UsuarioPermiso.builder()
                .userId(1L).permisoId(10L).otorgado((byte) 1).build());

        assertThat(entity.getUserId()).isEqualTo(1L);
        assertThat(entity.getOtorgado()).isEqualTo((byte) 1);
    }
}
