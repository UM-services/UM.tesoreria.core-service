package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetMaxOrdenContableProveedorMovimientoUseCaseImplTest {
    @Mock ProveedorMovimientoRepository repository;
    @InjectMocks GetMaxOrdenContableProveedorMovimientoUseCaseImpl useCase;

    @Test
    void devuelveCeroYMaximo() {
        var fecha = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        when(repository.findMaxOrdenContableByFecha(fecha)).thenReturn(Optional.empty());
        assertThat(useCase.maxOrdenContable(fecha)).isZero();
        when(repository.findMaxOrdenContableByFecha(fecha)).thenReturn(Optional.of(7));
        assertThat(useCase.maxOrdenContable(fecha)).isEqualTo(7);
    }
}
