package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.GeograficaResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.UsuarioChequeraGeografica;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioChequeraGeograficaDtoMapperTest {

    private final UsuarioChequeraGeograficaDtoMapper mapper = new UsuarioChequeraGeograficaDtoMapper();

    @Test
    void toResponse_whenDomainIsNull_returnsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponse_mapsScalarFields() {
        var domain = UsuarioChequeraGeografica.builder()
                .usuarioChequeraGeograficaId(1L).userId(10L).geograficaId(20).build();

        var response = mapper.toResponse(domain);

        assertThat(response.getUsuarioChequeraGeograficaId()).isEqualTo(1L);
        assertThat(response.getUserId()).isEqualTo(10L);
        assertThat(response.getGeograficaId()).isEqualTo(20);
        assertThat(response.getGeografica()).isNull();
    }

    @Test
    void toResponse_propagatesGeografica() {
        var domain = UsuarioChequeraGeografica.builder()
                .usuarioChequeraGeograficaId(1L).userId(10L).geograficaId(20)
                .geografica(GeograficaResumen.builder().geograficaId(20).nombre("Sede Norte").build())
                .build();

        var response = mapper.toResponse(domain);

        assertThat(response.getGeografica()).isNotNull();
        assertThat(response.getGeografica().getGeograficaId()).isEqualTo(20);
        assertThat(response.getGeografica().getNombre()).isEqualTo("Sede Norte");
    }
}
