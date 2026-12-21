package um.tesoreria.core.hexagonal.academico.plan.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.academico.plan.application.exception.PlanException;
import um.tesoreria.core.hexagonal.academico.plan.domain.model.Plan;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.CreatePlanUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetAllPlanUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetPlanByFacultadIdUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.GetPlanByUniqueUseCase;
import um.tesoreria.core.hexagonal.academico.plan.domain.ports.in.SaveAllPlanUseCase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlanServiceTest {

    private final GetAllPlanUseCase getAll = mock(GetAllPlanUseCase.class);
    private final GetPlanByFacultadIdUseCase getByFacultad = mock(GetPlanByFacultadIdUseCase.class);
    private final GetPlanByUniqueUseCase getByUnique = mock(GetPlanByUniqueUseCase.class);
    private final CreatePlanUseCase create = mock(CreatePlanUseCase.class);
    private final SaveAllPlanUseCase saveAll = mock(SaveAllPlanUseCase.class);

    private final PlanService service = new PlanService(getAll, getByFacultad, getByUnique, create, saveAll);

    @Test
    void delegatesListQueries() {
        Plan plan = Plan.builder().uniqueId(1L).facultadId(1).planId(2916).nombre("2026")
                .fecha(OffsetDateTime.parse("2026-01-01T00:00:00-03:00")).build();
        when(getAll.getAllPlan()).thenReturn(List.of(plan));
        when(getByFacultad.getPlanByFacultadId(1)).thenReturn(List.of(plan));

        assertThat(service.findAll()).containsExactly(plan);
        assertThat(service.findAllByFacultadId(1)).containsExactly(plan);
        assertThat(plan.getPlanKey()).isEqualTo("1.2916");
    }

    @Test
    void findByUniqueThrowsPlanException() {
        when(getByUnique.getPlanByUnique(1, 26)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByFacultadIdAndPlanId(1, 26))
                .isInstanceOf(PlanException.class)
                .hasMessage("Cannot find Plan 1/26");
    }

    @Test
    void delegatesCreateAndSaveAll() {
        Plan plan = Plan.builder().facultadId(1).planId(2).build();
        when(create.createPlan(plan)).thenReturn(plan);
        when(saveAll.saveAllPlan(List.of(plan))).thenReturn(List.of(plan));

        assertThat(service.add(plan)).isSameAs(plan);
        assertThat(service.saveAll(List.of(plan))).containsExactly(plan);
        verify(create).createPlan(plan);
        verify(saveAll).saveAllPlan(List.of(plan));
    }
}
