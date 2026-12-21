package um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ModelosFacultadTest {

    @Test
    void computedKeysMatchFacultyContracts() {
        CarreraFacultad carrera = new CarreraFacultad();
        carrera.setFacultadId(1);
        carrera.setPlanId(26);
        carrera.setCarreraId(5);

        InscripcionFacultad inscripcion = new InscripcionFacultad();
        inscripcion.setFacultadId(1);
        inscripcion.setPlanId(26);
        inscripcion.setCarreraId(5);
        inscripcion.setPersonaId(new BigDecimal("12345678"));
        inscripcion.setDocumentoId(1);

        PlanFacultad plan = new PlanFacultad();
        plan.setFacultadId(1);
        plan.setPlanId(26);

        PreInscripcionFacultad preInscripcion = new PreInscripcionFacultad();
        preInscripcion.setPersonaId(new BigDecimal("12345678"));
        preInscripcion.setDocumentoId(1);

        PreTurnoFacultad preTurno = new PreTurnoFacultad();
        preTurno.setFacultadId(1);
        preTurno.setLectivoId(37);
        preTurno.setGeograficaId(2);
        preTurno.setTurnoId(3);

        assertThat(carrera.getCarreraKey()).isEqualTo("1.26.5");
        assertThat(inscripcion.getCarreraKey()).isEqualTo("1.26.5");
        assertThat(inscripcion.getPlanKey()).isEqualTo("1.26");
        assertThat(inscripcion.getPersonaKey()).isEqualTo("12345678.1");
        assertThat(inscripcion.getLegajoKey()).isEqualTo("1.12345678.1");
        assertThat(plan.getPlanKey()).isEqualTo("1.26");
        assertThat(preInscripcion.getPersonaKey()).isEqualTo("12345678.1");
        assertThat(preTurno.getKey()).isEqualTo("1.37.2.3");
    }

    @Test
    void allNineModelsKeepTheirOwnPayloadTypes() {
        OffsetDateTime now = OffsetDateTime.parse("2026-12-19T10:00:00-03:00");
        assertThat(new BajaFacultad(1, BigDecimal.ONE, 1, 37, 9L, (byte) 1, (byte) 0, (byte) 0,
                (byte) 0, (byte) 0, "motivo", now).getBajaId()).isEqualTo(9L);
        InscripcionDetalleFacultad detalle = new InscripcionDetalleFacultad();
        detalle.setMateriaId("M1");
        assertThat(detalle.getMateriaId()).isEqualTo("M1");
        assertThat(new LegajoFacultad(BigDecimal.ONE, 1, 1, 4L, 2, 5L, 37, now, 26, 5,
                "hash", (byte) 0).getNumeroLegajo()).isEqualTo(5L);
        assertThat(new TituloEntregaFacultad(BigDecimal.ONE, 1, 1, 26, 5, 8L, now, now, 7L,
                2, "min", "formula", "grado", "trabajo", BigDecimal.ONE, 1, now, "M1", "L1", 3L, 2)
                .getTituloentregaId()).isEqualTo(8L);
    }
}
