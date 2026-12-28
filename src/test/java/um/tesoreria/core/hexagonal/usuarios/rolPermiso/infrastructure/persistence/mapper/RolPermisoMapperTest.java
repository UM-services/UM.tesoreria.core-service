package um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.domain.model.RolPermiso;
import um.tesoreria.core.hexagonal.usuarios.rolPermiso.infrastructure.persistence.entity.RolPermisoEntity;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class RolPermisoMapperTest {

    private final RolPermisoMapper mapper = new RolPermisoMapper();

    @Test
    void toDomain_whenNull_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsScalarsOnly() {
        var entity = RolPermisoEntity.builder()
                .rolPermisoId(1L).rolId(5L).permisoId(10L).build();
        entity.setCreated(LocalDateTime.of(2026, 1, 1, 10, 0));
        entity.setUpdated(LocalDateTime.of(2026, 1, 2, 10, 0));

        var domain = mapper.toDomain(entity);

        assertThat(domain.getRolPermisoId()).isEqualTo(1L);
        assertThat(domain.getRolId()).isEqualTo(5L);
        assertThat(domain.getPermisoId()).isEqualTo(10L);
        assertThat(domain.getCreated()).isEqualTo(LocalDateTime.of(2026, 1, 1, 10, 0));
        assertThat(domain.getRol()).isNull();
        assertThat(domain.getPermiso()).isNull();
    }

    @Test
    void toEntity_mapsScalars() {
        var domain = RolPermiso.builder().rolPermisoId(1L).rolId(5L).permisoId(10L).build();

        var entity = mapper.toEntity(domain);

        assertThat(entity.getRolPermisoId()).isEqualTo(1L);
        assertThat(entity.getRolId()).isEqualTo(5L);
        assertThat(entity.getPermisoId()).isEqualTo(10L);
    }
}
