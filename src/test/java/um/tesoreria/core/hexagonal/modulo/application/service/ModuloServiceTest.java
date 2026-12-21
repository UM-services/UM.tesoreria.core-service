package um.tesoreria.core.hexagonal.modulo.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.modulo.domain.model.Modulo;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.CreateModuloUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.DeleteModuloUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.GetAllModuloUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.GetModuloByIdUseCase;
import um.tesoreria.core.hexagonal.modulo.domain.ports.in.UpdateModuloUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ModuloServiceTest {

    private final GetAllModuloUseCase getAll = mock(GetAllModuloUseCase.class);
    private final GetModuloByIdUseCase getById = mock(GetModuloByIdUseCase.class);
    private final CreateModuloUseCase create = mock(CreateModuloUseCase.class);
    private final UpdateModuloUseCase update = mock(UpdateModuloUseCase.class);
    private final DeleteModuloUseCase delete = mock(DeleteModuloUseCase.class);
    private final ModuloService service = new ModuloService(getAll, getById, create, update, delete);

    @Test
    void delegatesCrudOperations() {
        Modulo modulo = Modulo.builder().moduloId(1).nombre("Chequeras").build();
        when(getAll.getAllModulo()).thenReturn(List.of(modulo));
        when(getById.getModuloById(1)).thenReturn(Optional.of(modulo));
        when(create.createModulo(modulo)).thenReturn(modulo);
        when(update.updateModulo(modulo)).thenReturn(modulo);

        assertThat(service.findAll()).containsExactly(modulo);
        assertThat(service.findById(1)).contains(modulo);
        assertThat(service.create(modulo)).isSameAs(modulo);
        assertThat(service.update(modulo)).isSameAs(modulo);
        service.delete(1);

        verify(delete).deleteModulo(1);
    }
}
