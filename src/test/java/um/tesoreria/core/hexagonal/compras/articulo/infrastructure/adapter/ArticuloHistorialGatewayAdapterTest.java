package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.gestion.escrituraHistorial.domain.ports.in.RegistrarEscrituraHistorialUseCase;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ArticuloHistorialGatewayAdapterTest {

    private final RegistrarEscrituraHistorialUseCase useCase = mock(RegistrarEscrituraHistorialUseCase.class);
    private final ArticuloHistorialGatewayAdapter adapter = new ArticuloHistorialGatewayAdapter(useCase);

    @Test
    void delegaLasTresOperacionesDelHistorial() {
        var antes = "antes";
        var despues = "despues";

        adapter.registrarAlta("articulo", "1", despues);
        adapter.registrarEdicion("articulo", "1", antes, despues);
        adapter.registrarBaja("articulo", "1", antes);

        verify(useCase).registrarAlta("articulo", "1", despues);
        verify(useCase).registrarEdicion("articulo", "1", antes, despues);
        verify(useCase).registrarBaja("articulo", "1", antes);
    }
}
