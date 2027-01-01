package um.tesoreria.core.hexagonal.dependencias.facultadGrupo.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.model.FacultadGrupo;
import um.tesoreria.core.hexagonal.dependencias.facultadGrupo.domain.ports.in.GetFacultadGrupoByGrupoUseCase;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FacultadGrupoServiceTest {

    @Test
    void delegatesGroupQuery() {
        GetFacultadGrupoByGrupoUseCase useCase = mock(GetFacultadGrupoByGrupoUseCase.class);
        List<FacultadGrupo> expected = List.of(FacultadGrupo.builder().facultadId(1).grupo(3).build());
        when(useCase.getFacultadGrupoByGrupo(3)).thenReturn(expected);

        assertThat(new FacultadGrupoService(useCase).findAllByGrupo(3)).isSameAs(expected);
    }
}
