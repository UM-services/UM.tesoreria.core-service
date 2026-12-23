package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.FacultadResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioResumen;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioChequeraFacultadDtoMapperTest {

    private final UsuarioChequeraFacultadDtoMapper mapper = new UsuarioChequeraFacultadDtoMapper();

    @Test
    void toResponse_mapsEscalaresYAnidados() {
        var domain = UsuarioChequeraFacultad.builder()
                .usuarioChequeraFacultadId(1L).userId(10L).facultadId(20)
                .usuario(UsuarioResumen.builder().userId(10L).login("ana").build())
                .facultad(FacultadResumen.builder().facultadId(20).nombre("Ingeniería").build())
                .build();

        var response = mapper.toResponse(domain);

        assertThat(response.getUsuario().getLogin()).isEqualTo("ana");
        assertThat(response.getFacultad().getNombre()).isEqualTo("Ingeniería");
    }

    @Test
    void toResponse_sinAnidadosMapeaNull() {
        var response = mapper.toResponse(UsuarioChequeraFacultad.builder().usuarioChequeraFacultadId(1L).build());

        assertThat(response.getUsuario()).isNull();
        assertThat(response.getFacultad()).isNull();
    }
}
