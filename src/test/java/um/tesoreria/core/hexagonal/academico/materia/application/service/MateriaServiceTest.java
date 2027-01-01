package um.tesoreria.core.hexagonal.academico.materia.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.academico.materia.application.exception.MateriaException;
import um.tesoreria.core.hexagonal.academico.materia.domain.model.Materia;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetAllMateriaUseCase;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetMateriaByUniqueUseCase;
import um.tesoreria.core.hexagonal.academico.materia.domain.ports.in.GetMateriasByFacultadIdUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MateriaServiceTest {

    private final GetAllMateriaUseCase getAll = mock(GetAllMateriaUseCase.class);
    private final GetMateriasByFacultadIdUseCase getByFacultad = mock(GetMateriasByFacultadIdUseCase.class);
    private final GetMateriaByUniqueUseCase getByUnique = mock(GetMateriaByUniqueUseCase.class);
    private final MateriaService service = new MateriaService(getAll, getByFacultad, getByUnique);

    @Test
    void delegaListadosYBuscaPorClaveUnica() {
        Materia materia = Materia.builder().facultadId(1).planId(2).materiaId("MAT").nombre("Materia").build();
        when(getAll.getAll()).thenReturn(List.of(materia));
        when(getByFacultad.getByFacultadId(1)).thenReturn(List.of(materia));
        when(getByUnique.getByUnique(1, 2, "MAT")).thenReturn(Optional.of(materia));

        assertThat(service.findAll()).containsExactly(materia);
        assertThat(service.findAllByFacultadId(1)).containsExactly(materia);
        assertThat(service.findByUnique(1, 2, "MAT")).isSameAs(materia);
    }

    @Test
    void lanzaExcepcionConElMensajeLegacySiNoExiste() {
        when(getByUnique.getByUnique(1, 2, "X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByUnique(1, 2, "X"))
                .isInstanceOf(MateriaException.class)
                .hasMessage("Cannot find Materia 1/2/X");
    }
}
