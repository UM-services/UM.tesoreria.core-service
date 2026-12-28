package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.UsuarioChequeraClaseChequera;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.persistence.entity.UsuarioChequeraClaseChequeraEntity;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioChequeraClaseChequeraMapperTest {

    private final UsuarioChequeraClaseChequeraMapper mapper = new UsuarioChequeraClaseChequeraMapper();

    @Test
    void toDomain_whenEntityIsNull_returnsNull() {
        assertThat(mapper.toDomain(null)).isNull();
    }

    @Test
    void toDomain_mapsScalarFields() {
        var entity = UsuarioChequeraClaseChequeraEntity.builder()
                .usuarioChequeraClaseChequeraId(1L).userId(10L).claseChequeraId(20).build();

        var domain = mapper.toDomain(entity);

        assertThat(domain.getUsuarioChequeraClaseChequeraId()).isEqualTo(1L);
        assertThat(domain.getUserId()).isEqualTo(10L);
        assertThat(domain.getClaseChequeraId()).isEqualTo(20);
        assertThat(domain.getClaseChequera()).isNull();
    }

    @Test
    void toEntity_whenDomainIsNull_returnsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void toEntity_mapsScalarFields() {
        var domain = UsuarioChequeraClaseChequera.builder()
                .usuarioChequeraClaseChequeraId(1L).userId(10L).claseChequeraId(20).build();

        var entity = mapper.toEntity(domain);

        assertThat(entity.getUsuarioChequeraClaseChequeraId()).isEqualTo(1L);
        assertThat(entity.getUserId()).isEqualTo(10L);
        assertThat(entity.getClaseChequeraId()).isEqualTo(20);
    }
}
