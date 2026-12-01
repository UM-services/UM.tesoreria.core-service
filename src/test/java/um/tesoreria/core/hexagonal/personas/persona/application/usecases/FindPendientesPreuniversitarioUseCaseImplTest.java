package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.extern.consumer.LegajoFacultadConsumer;
import um.tesoreria.core.extern.consumer.PreInscripcionFacultadConsumer;
import um.tesoreria.core.extern.model.kotlin.LegajoFacultad;
import um.tesoreria.core.extern.model.kotlin.PreInscripcionFacultad;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraSerieException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service.ChequeraSerieService;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.kotlin.model.Carrera;
import um.tesoreria.core.kotlin.model.Plan;
import um.tesoreria.core.service.CarreraService;
import um.tesoreria.core.service.PlanService;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPendientesPreuniversitarioUseCaseImplTest {

    @Mock
    private PreInscripcionFacultadConsumer preInscripcionFacultadConsumer;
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
    private FindPendientesPreuniversitarioUseCaseImpl useCase;

    @Test
    void devuelvePreinscriptosConPlanCarreraYObservaciones() {
        when(preInscripcionFacultadConsumer.findAllByPreInscriptos(1, 2026, 4))
                .thenReturn(List.of(preinscripto("Falta documentación")));
        when(chequeraSerieService.findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2025, 4))
                .thenThrow(new ChequeraSerieException(BigDecimal.ONE, 1, 1));
        when(legajoFacultadConsumer.findByPersona(1, BigDecimal.ONE, 1)).thenReturn(legajo());
        when(personaKeyService.findAllByUnifiedIn(anyList(), anyList())).thenReturn(List.of(persona()));
        when(planService.findAllByFacultadId(1)).thenReturn(List.of(plan()));
        when(carreraService.findAllByFacultadId(1)).thenReturn(List.of(carrera()));

        List<PendienteChequera> resultado = useCase.findPendientes(1, 2026, 4);

        assertThat(resultado).hasSize(1);
        PendienteChequera pendiente = resultado.getFirst();
        assertThat(pendiente.getPlanNombre()).isEqualTo("Plan 10");
        assertThat(pendiente.getCarreraNombre()).isEqualTo("Carrera 20");
        assertThat(pendiente.getObservaciones()).isEqualTo("Falta documentación");
    }

    @Test
    void excluyePreinscriptosConChequera() {
        when(preInscripcionFacultadConsumer.findAllByPreInscriptos(1, 2026, 4))
                .thenReturn(List.of(preinscripto("")));
        when(chequeraSerieService.findPreuniversitarioByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2025, 4))
                .thenReturn(ChequeraSerie.builder().build());

        List<PendienteChequera> resultado = useCase.findPendientes(1, 2026, 4);

        assertThat(resultado).isEmpty();
    }

    private PreInscripcionFacultad preinscripto(String observaciones) {
        PreInscripcionFacultad preinscripto = new PreInscripcionFacultad();
        preinscripto.setFacultadId(1);
        preinscripto.setLectivoId(2026);
        preinscripto.setGeograficaId(4);
        preinscripto.setPersonaId(BigDecimal.ONE);
        preinscripto.setDocumentoId(1);
        preinscripto.setObservaciones(observaciones);
        return preinscripto;
    }

    private LegajoFacultad legajo() {
        LegajoFacultad legajo = new LegajoFacultad();
        legajo.setFacultadId(1);
        legajo.setPersonaId(BigDecimal.ONE);
        legajo.setDocumentoId(1);
        legajo.setPlanId(10);
        legajo.setCarreraId(20);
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
