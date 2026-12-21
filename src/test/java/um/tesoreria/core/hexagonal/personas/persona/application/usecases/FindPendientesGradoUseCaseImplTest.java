package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.extern.consumer.InscripcionFacultadConsumer;
import um.tesoreria.core.extern.consumer.LegajoFacultadConsumer;
import um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model.InscripcionFacultad;
import um.tesoreria.core.hexagonal.extern.facultad.modelo.domain.model.LegajoFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.carrera.application.service.CarreraService;
import um.tesoreria.core.hexagonal.academico.plan.application.service.PlanService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPendientesGradoUseCaseImplTest {

    @Mock
    private InscripcionFacultadConsumer inscripcionFacultadConsumer;
    @Mock
    private LegajoFacultadConsumer legajoFacultadConsumer;
    @Mock
    private ChequeraSerieService chequeraSerieService;
    @Mock
    private PersonaKeyService personaKeyService;
    @Mock
    private PlanService planService;
    @Mock
    private CarreraService carreraService;
    @InjectMocks
    private FindPendientesGradoUseCaseImpl useCase;

    @Test
    void devuelvePendientesConPlanYCarrera() {
        InscripcionFacultad inscripto = inscripto();
        when(inscripcionFacultadConsumer.findAllByCursoSinProvisoria(1, 2026, 4, 0))
                .thenReturn(List.of(inscripto));
        when(chequeraSerieService.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2026, 4))
                .thenThrow(new ChequeraSerieException(BigDecimal.ONE, 1, 1));
        when(legajoFacultadConsumer.findByPersona(1, BigDecimal.ONE, 1)).thenReturn(legajo((byte) 0));
        when(personaKeyService.findAllByUnifiedIn(anyList(), anyList())).thenReturn(List.of(persona()));
        when(planService.findAllByFacultadId(1)).thenReturn(List.of(plan()));
        when(carreraService.findAllByFacultadId(1)).thenReturn(List.of(carrera()));

        List<PendienteChequera> resultado = useCase.findPendientes(1, 2026, 4, 0);

        assertThat(resultado).hasSize(1);
        PendienteChequera pendiente = resultado.getFirst();
        assertThat(pendiente.getPersonaId()).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(pendiente.getApellidoNombre()).isEqualTo("Perez, Ana");
        assertThat(pendiente.getPlanNombre()).isEqualTo("Plan 10");
        assertThat(pendiente.getCarreraNombre()).isEqualTo("Carrera 20");
    }

    @Test
    void excluyeAlumnosConChequera() {
        when(inscripcionFacultadConsumer.findAllByCursoSinProvisoria(1, 2026, 4, 0))
                .thenReturn(List.of(inscripto()));
        when(chequeraSerieService.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2026, 4))
                .thenReturn(ChequeraSerie.builder().build());

        List<PendienteChequera> resultado = useCase.findPendientes(1, 2026, 4, 0);

        assertThat(resultado).isEmpty();
    }

    @Test
    void excluyeAlumnosDeIntercambio() {
        when(inscripcionFacultadConsumer.findAllByCursoSinProvisoria(1, 2026, 4, 0))
                .thenReturn(List.of(inscripto()));
        when(chequeraSerieService.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2026, 4))
                .thenThrow(new ChequeraSerieException(BigDecimal.ONE, 1, 1));
        when(legajoFacultadConsumer.findByPersona(any(), any(), any())).thenReturn(legajo((byte) 1));

        List<PendienteChequera> resultado = useCase.findPendientes(1, 2026, 4, 0);

        assertThat(resultado).isEmpty();
    }

    private InscripcionFacultad inscripto() {
        InscripcionFacultad inscripto = new InscripcionFacultad();
        inscripto.setFacultadId(1);
        inscripto.setPersonaId(BigDecimal.ONE);
        inscripto.setDocumentoId(1);
        inscripto.setLectivoId(2026);
        inscripto.setPlanId(10);
        inscripto.setCarreraId(20);
        inscripto.setCurso(0);
        inscripto.setObservaciones("");
        return inscripto;
    }

    private LegajoFacultad legajo(byte intercambio) {
        LegajoFacultad legajo = new LegajoFacultad();
        legajo.setFacultadId(1);
        legajo.setPersonaId(BigDecimal.ONE);
        legajo.setDocumentoId(1);
        legajo.setPlanId(10);
        legajo.setCarreraId(20);
        legajo.setIntercambio(intercambio);
        return legajo;
    }

    private PersonaKey persona() {
        return PersonaKey.builder()
                .unified("1.1")
                .personaId(BigDecimal.ONE)
                .documentoId(1)
                .apellido("Perez")
                .nombre("Ana")
                .build();
    }

    private Plan plan() {
        return new Plan(null, 1, 10, "Plan 10", OffsetDateTime.now(), (byte) 0);
    }

    private Carrera carrera() {
        Carrera carrera = new Carrera();
        carrera.setFacultadId(1);
        carrera.setPlanId(10);
        carrera.setCarreraId(20);
        carrera.setNombre("Carrera 20");
        return carrera;
    }

}
