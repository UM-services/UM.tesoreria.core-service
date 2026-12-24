package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model;

import tools.jackson.databind.DeserializationFeature;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

class CursoHaberesMappingTest {

    private final JsonMapper mapper = JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build();

    @Test
    void deserializaLosIdsQueDevuelveHaberes() {
        String json = """
                {"cursoId":10,"nombre":"Curso","facultadId":2,"geograficaId":3,"nivelId":4}
                """;

        CursoHaberes curso = mapper.readValue(json, CursoHaberes.class);

        assertThat(curso.getCursoId()).isEqualTo(10L);
        assertThat(curso.getFacultadId()).isEqualTo(2);
        assertThat(curso.getGeograficaId()).isEqualTo(3);
        assertThat(curso.getNivelId()).isEqualTo(4);
    }

    @Test
    void deserializaFacultadYGeograficaAnidadas() {
        String json = """
                {"cursoId":10,"nombre":"Curso","facultadId":4,"geograficaId":2,
                 "facultad":{"facultadId":4,"nombre":"Facultad de Ciencias de la Salud","server":"192.168.1.3","dsn":"fcs"},
                 "geografica":{"geograficaId":2,"nombre":"San Rafael","sinChequera":0}}
                """;

        CursoHaberes curso = mapper.readValue(json, CursoHaberes.class);

        assertThat(curso.getFacultad().getFacultadId()).isEqualTo(4);
        assertThat(curso.getFacultad().getNombre()).isEqualTo("Facultad de Ciencias de la Salud");
        assertThat(curso.getFacultad().getServer()).isEqualTo("192.168.1.3");
        assertThat(curso.getGeografica().getGeograficaId()).isEqualTo(2);
        assertThat(curso.getGeografica().getNombre()).isEqualTo("San Rafael");
        assertThat(curso.getGeografica().getSinChequera()).isEqualTo((byte) 0);
    }
}
