package um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.academico.carrera.domain.model.Carrera;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase;
import um.tesoreria.core.hexagonal.academico.carrera.domain.ports.in.GetCarreraByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.Legajo;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.LegajoCarrera;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.entity.LegajoEntity;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.mapper.LegajoMapper;
import um.tesoreria.core.hexagonal.personas.legajo.infrastructure.persistence.repository.JpaLegajoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaLegajoRepositoryAdapterTest {

    @Mock
    private JpaLegajoRepository jpaRepository;
    @Mock
    private GetCarreraByFacultadIdUseCase getCarreraByFacultadIdUseCase;
    @Mock
    private GetCarreraByFacultadIdAndPlanIdAndCarreraIdUseCase getCarreraByUniqueUseCase;

    private JpaLegajoRepositoryAdapter adapter() {
        return new JpaLegajoRepositoryAdapter(jpaRepository, new LegajoMapper(),
                getCarreraByFacultadIdUseCase, getCarreraByUniqueUseCase);
    }

    @Test
    void enriqueceLaCarreraEnLecturasPorUnique() {
        LegajoEntity entity = LegajoEntity.builder()
                .legajoId(15L)
                .personaId(new BigDecimal("1001"))
                .documentoId(1)
                .facultadId(15)
                .planId(2)
                .carreraId(3)
                .build();
        when(jpaRepository.findByFacultadIdAndPersonaIdAndDocumentoId(15, new BigDecimal("1001"), 1))
                .thenReturn(Optional.of(entity));
        when(getCarreraByUniqueUseCase.getCarreraByFacultadIdAndPlanIdAndCarreraId(15, 2, 3))
                .thenReturn(Optional.of(Carrera.builder()
                        .uniqueId(99L).facultadId(15).planId(2).carreraId(3)
                        .nombre("Ingeniería").iniciales("ING").titulo("Ingeniero")
                        .trabajofinal((byte) 1).resolucion("RES").chequeraunica((byte) 1)
                        .bloqueId(4).obligatorias(5).optativas(6).vigente((byte) 1).build()));

        Legajo legajo = adapter().findByFacultadIdAndPersonaIdAndDocumentoId(15, new BigDecimal("1001"), 1)
                .orElseThrow();

        assertThat(legajo.getLegajoId()).isEqualTo(15L);
        LegajoCarrera carrera = legajo.getCarrera();
        assertThat(carrera).isNotNull();
        assertThat(carrera.getUniqueId()).isEqualTo(99L);
        assertThat(carrera.getNombre()).isEqualTo("Ingeniería");
        assertThat(carrera.getChequeraunica()).isEqualTo((byte) 1);
        assertThat(carrera.getCarreraKey()).isEqualTo("15.2.3");
    }

    @Test
    void elAltaConservaLaCarreraDelDominioSinConsultarElCatalogo() {
        LegajoCarrera carrera = LegajoCarrera.builder()
                .uniqueId(99L).facultadId(15).planId(2).carreraId(3).nombre("Ingeniería").build();
        Legajo legajo = Legajo.builder()
                .personaId(new BigDecimal("1001")).documentoId(1).facultadId(15)
                .planId(2).carreraId(3).carrera(carrera).build();
        when(jpaRepository.save(any(LegajoEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Legajo guardado = adapter().save(legajo);

        assertThat(guardado.getCarrera()).isSameAs(carrera);
        assertThat(guardado.getFacultadId()).isEqualTo(15);
        assertThat(guardado.getCarreraId()).isEqualTo(3);
        verify(jpaRepository).save(any(LegajoEntity.class));
        verifyNoInteractions(getCarreraByFacultadIdUseCase, getCarreraByUniqueUseCase);
    }

    @Test
    void elListadoResuelveLasCarrerasDeLaFacultadEnBloque() {
        when(jpaRepository.findAllByFacultadId(15)).thenReturn(List.of(
                LegajoEntity.builder().legajoId(1L).facultadId(15).planId(2).carreraId(3).build(),
                LegajoEntity.builder().legajoId(2L).facultadId(15).planId(9).carreraId(8).build()));
        when(getCarreraByFacultadIdUseCase.getCarreraByFacultadId(15)).thenReturn(List.of(
                Carrera.builder().uniqueId(99L).facultadId(15).planId(2).carreraId(3)
                        .nombre("Ingeniería").build()));

        List<Legajo> legajos = adapter().findAllByFacultadId(15);

        assertThat(legajos).hasSize(2);
        assertThat(legajos.get(0).getCarrera().getNombre()).isEqualTo("Ingeniería");
        assertThat(legajos.get(1).getCarrera()).isNull();
    }

}
