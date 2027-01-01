package um.tesoreria.core.hexagonal.contratos.categoriaContratado.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.model.CategoriaContratado;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.CreateCategoriaContratadoUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.DeleteCategoriaContratadoUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.GetAllCategoriaContratadoUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.GetCategoriaContratadoByIdUseCase;
import um.tesoreria.core.hexagonal.contratos.categoriaContratado.domain.ports.in.UpdateCategoriaContratadoUseCase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoriaContratadoServiceTest {

    private final GetAllCategoriaContratadoUseCase getAll = mock(GetAllCategoriaContratadoUseCase.class);
    private final GetCategoriaContratadoByIdUseCase getById = mock(GetCategoriaContratadoByIdUseCase.class);
    private final CreateCategoriaContratadoUseCase create = mock(CreateCategoriaContratadoUseCase.class);
    private final UpdateCategoriaContratadoUseCase update = mock(UpdateCategoriaContratadoUseCase.class);
    private final DeleteCategoriaContratadoUseCase delete = mock(DeleteCategoriaContratadoUseCase.class);
    private final CategoriaContratadoService service = new CategoriaContratadoService(getAll, getById, create, update, delete);

    @Test
    void delegatesCrudOperations() {
        CategoriaContratado categoria = CategoriaContratado.builder().categoriaId(1).nombre("Titular")
                .importe(new BigDecimal("100.00")).build();
        when(getAll.getAllCategoriaContratado()).thenReturn(List.of(categoria));
        when(getById.getCategoriaContratadoById(1)).thenReturn(Optional.of(categoria));
        when(create.createCategoriaContratado(categoria)).thenReturn(categoria);
        when(update.updateCategoriaContratado(categoria)).thenReturn(categoria);

        assertThat(service.findAll()).containsExactly(categoria);
        assertThat(service.findById(1)).contains(categoria);
        assertThat(service.create(categoria)).isSameAs(categoria);
        assertThat(service.update(categoria)).isSameAs(categoria);
        service.delete(1);

        verify(delete).deleteCategoriaContratado(1);
    }
}
