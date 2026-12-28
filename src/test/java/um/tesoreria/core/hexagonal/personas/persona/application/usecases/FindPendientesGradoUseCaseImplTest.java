package um.tesoreria.core.hexagonal.personas.persona.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaKeyService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PendienteChequera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaCarrera;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaChequeraSerie;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaInscripcionFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLegajoFacultad;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPlan;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaAcademicoGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaChequeraGateway;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaFacultadGateway;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FindPendientesGradoUseCaseImplTest {

    @Mock
    private PersonaFacultadGateway personaFacultadGateway;
    @Mock
    private PersonaChequeraGateway personaChequeraGateway;
    @Mock
    private PersonaKeyService personaKeyService;
    @Mock
    private PersonaAcademicoGateway personaAcademicoGateway;

    private FindPendientesGradoUseCaseImpl useCase() {
        return new FindPendientesGradoUseCaseImpl(personaFacultadGateway, personaChequeraGateway,
                personaKeyService, personaAcademicoGateway);
    }

    @Test
    void devuelvePendientesConPlanYCarrera() {
        PersonaInscripcionFacultad inscripto = inscripto();
        when(personaFacultadGateway.findInscriptosByCursoSinProvisoria(1, 2026, 4, 0))
                .thenReturn(List.of(inscripto));
        when(personaChequeraGateway.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2026, 4))
                .thenReturn(Optional.empty());
        when(personaFacultadGateway.findLegajoByPersona(1, BigDecimal.ONE, 1)).thenReturn(legajo((byte) 0));
        when(personaKeyService.findAllByUnifiedIn(anyList(), anyList())).thenReturn(List.of(persona()));
        when(personaAcademicoGateway.findPlanesByFacultadId(1)).thenReturn(List.of(plan()));
        when(personaAcademicoGateway.findCarrerasByFacultadId(1)).thenReturn(List.of(carrera()));

        List<PendienteChequera> resultado = useCase().findPendientes(1, 2026, 4, 0);

        assertThat(resultado).hasSize(1);
        PendienteChequera pendiente = resultado.getFirst();
        assertThat(pendiente.getPersonaId()).isEqualByComparingTo(BigDecimal.ONE);
        assertThat(pendiente.getApellidoNombre()).isEqualTo("Perez, Ana");
        assertThat(pendiente.getPlanNombre()).isEqualTo("Plan 10");
        assertThat(pendiente.getCarreraNombre()).isEqualTo("Carrera 20");
    }

    @Test
    void excluyeAlumnosConChequera() {
        when(personaFacultadGateway.findInscriptosByCursoSinProvisoria(1, 2026, 4, 0))
                .thenReturn(List.of(inscripto()));
        when(personaChequeraGateway.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2026, 4))
                .thenReturn(Optional.of(PersonaChequeraSerie.builder().build()));

        List<PendienteChequera> resultado = useCase().findPendientes(1, 2026, 4, 0);

        assertThat(resultado).isEmpty();
    }

    @Test
    void excluyeAlumnosDeIntercambio() {
        when(personaFacultadGateway.findInscriptosByCursoSinProvisoria(1, 2026, 4, 0))
                .thenReturn(List.of(inscripto()));
        when(personaChequeraGateway.findGradoByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
                BigDecimal.ONE, 1, 1, 2026, 4))
                .thenReturn(Optional.empty());
        when(personaFacultadGateway.findLegajoByPersona(1, BigDecimal.ONE, 1)).thenReturn(legajo((byte) 1));

        List<PendienteChequera> resultado = useCase().findPendientes(1, 2026, 4, 0);

        assertThat(resultado).isEmpty();
    }

    private PersonaInscripcionFacultad inscripto() {
        PersonaInscripcionFacultad inscripto = new PersonaInscripcionFacultad();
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

    private PersonaLegajoFacultad legajo(byte intercambio) {
        PersonaLegajoFacultad legajo = new PersonaLegajoFacultad();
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

    private PersonaPlan plan() {
        return PersonaPlan.builder().planId(10).nombre("Plan 10").build();
    }

    private PersonaCarrera carrera() {
        return PersonaCarrera.builder()
                .planId(10)
                .carreraId(20)
                .nombre("Carrera 20")
                .build();
    }

}
