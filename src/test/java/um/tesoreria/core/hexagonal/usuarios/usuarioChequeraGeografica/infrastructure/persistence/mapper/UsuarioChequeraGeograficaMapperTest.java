package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.UsuarioChequeraGeografica;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.persistence.entity.UsuarioChequeraGeograficaEntity;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioChequeraGeograficaMapperTest {

    private final UsuarioChequeraGeograficaMapper mapper = new UsuarioChequeraGeograficaMapper();

    @Test
    void toDomain_whenEntityIsNull_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsScalarFields() {
        var entity = UsuarioChequeraGeograficaEntity.builder()
                .usuarioChequeraGeograficaId(1L).userId(10L).geograficaId(20).build();

        var domain = mapper.toDomain(entity);

        assertThat(domain.getUsuarioChequeraGeograficaId()).isEqualTo(1L);
        assertThat(domain.getUserId()).isEqualTo(10L);
        assertThat(domain.getGeograficaId()).isEqualTo(20);
        assertThat(domain.getGeografica()).isNull();
    }

    @Test
    void toEntity_whenDomainIsNull_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void toEntity_mapsScalarFields() {
        var domain = UsuarioChequeraGeografica.builder()
                .usuarioChequeraGeograficaId(1L).userId(10L).geograficaId(20).build();

        var entity = mapper.toEntity(domain);

        assertThat(entity.getUsuarioChequeraGeograficaId()).isEqualTo(1L);
        assertThat(entity.getUserId()).isEqualTo(10L);
        assertThat(entity.getGeograficaId()).isEqualTo(20);
    }
}
