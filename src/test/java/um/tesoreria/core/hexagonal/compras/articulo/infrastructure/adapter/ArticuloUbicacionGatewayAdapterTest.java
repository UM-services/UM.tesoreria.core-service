package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in.DeleteUbicacionArticulosByArticuloResultUseCase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ArticuloUbicacionGatewayAdapterTest {

    private final DeleteUbicacionArticulosByArticuloResultUseCase useCase =
            mock(DeleteUbicacionArticulosByArticuloResultUseCase.class);
    private final ArticuloUbicacionGatewayAdapter adapter = new ArticuloUbicacionGatewayAdapter(useCase);

    @Test
    void traduceExito() {
        when(useCase.eliminarPorArticulo(7L))
                .thenReturn(DeleteUbicacionArticulosByArticuloResultUseCase.Resultado.ok());

        var result = adapter.eliminarVinculos(7L);

        assertThat(result.eliminado()).isTrue();
        assertThat(result.reintentable()).isFalse();
        assertThat(result.bloqueado()).isFalse();
    }

    @Test
    void traduceConflictoConSusBanderas() {
        when(useCase.eliminarPorArticulo(7L))
                .thenReturn(DeleteUbicacionArticulosByArticuloResultUseCase.Resultado.conflicto(true, false));

        var result = adapter.eliminarVinculos(7L);

        assertThat(result.eliminado()).isFalse();
        assertThat(result.reintentable()).isTrue();
        assertThat(result.bloqueado()).isFalse();
    }
}
