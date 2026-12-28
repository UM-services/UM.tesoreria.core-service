package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.ClaseChequeraResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.UsuarioChequeraClaseChequera;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioChequeraClaseChequeraDtoMapperTest {

    private final UsuarioChequeraClaseChequeraDtoMapper mapper = new UsuarioChequeraClaseChequeraDtoMapper();

    @Test
    void toResponse_whenDomainIsNull_returnsNull() {
        assertThat(mapper.toResponse(null)).isNull();
    }

    @Test
    void toResponse_mapsScalarFields() {
        var domain = UsuarioChequeraClaseChequera.builder()
                .usuarioChequeraClaseChequeraId(1L).userId(10L).claseChequeraId(20).build();

        var response = mapper.toResponse(domain);

        assertThat(response.getUsuarioChequeraClaseChequeraId()).isEqualTo(1L);
        assertThat(response.getUserId()).isEqualTo(10L);
        assertThat(response.getClaseChequeraId()).isEqualTo(20);
        assertThat(response.getClaseChequera()).isNull();
    }

    @Test
    void toResponse_propagatesClaseChequera() {
        var domain = UsuarioChequeraClaseChequera.builder()
                .usuarioChequeraClaseChequeraId(1L).userId(10L).claseChequeraId(20)
                .claseChequera(ClaseChequeraResumen.builder().claseChequeraId(20).nombre("Planilla").build())
                .build();

        var response = mapper.toResponse(domain);

        assertThat(response.getClaseChequera()).isNotNull();
        assertThat(response.getClaseChequera().getClaseChequeraId()).isEqualTo(20);
        assertThat(response.getClaseChequera().getNombre()).isEqualTo("Planilla");
    }
}
