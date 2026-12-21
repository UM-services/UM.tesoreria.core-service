package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.persistence.entity.UsuarioChequeraFacultadEntity;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioChequeraFacultadMapperTest {

    private final UsuarioChequeraFacultadMapper mapper = new UsuarioChequeraFacultadMapper();

    @Test
    void toDomain_mapsEscalares() {
        var entity = UsuarioChequeraFacultadEntity.builder()
                .usuarioChequeraFacultadId(1L).userId(10L).facultadId(20).build();

        var domain = mapper.toDomain(entity);

        assertThat(domain.getUsuarioChequeraFacultadId()).isEqualTo(1L);
        assertThat(domain.getUserId()).isEqualTo(10L);
        assertThat(domain.getFacultadId()).isEqualTo(20);
        assertThat(domain.getUsuario()).isNull();
        assertThat(domain.getFacultad()).isNull();
    }

    @Test
    void toEntity_mapsEscalares() {
        var entity = mapper.toEntity(UsuarioChequeraFacultad.builder()
                .usuarioChequeraFacultadId(1L).userId(10L).facultadId(20).build());

        assertThat(entity.getUsuarioChequeraFacultadId()).isEqualTo(1L);
        assertThat(entity.getUserId()).isEqualTo(10L);
        assertThat(entity.getFacultadId()).isEqualTo(20);
    }
}
