package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class LockProveedorMovimientosByIdsUseCaseImplTest {

    private final ProveedorMovimientoRepository repository = mock(ProveedorMovimientoRepository.class);
    private final LockProveedorMovimientosByIdsUseCaseImpl useCase = new LockProveedorMovimientosByIdsUseCaseImpl(repository);

    @Test
    void bloqueaPorIdAscendenteSinRepetir() {
        useCase.lockProveedorMovimientosByIds(List.of(20L, 10L, 20L));

        verify(repository).lockAllByIds(List.of(10L, 20L));
    }

    @Test
    void sinIdsNoConsulta() {
        assertThat(useCase.lockProveedorMovimientosByIds(List.of())).isEmpty();
        verifyNoInteractions(repository);
    }
}
