package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.extern;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.SyncLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.SyncProvinciaUseCase;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class UbicacionDomicilioAdapterTest {

    @Test
    void sincronizaProvinciaYLocalidadEnOrden() {
        SyncProvinciaUseCase provinciaUseCase = mock(SyncProvinciaUseCase.class);
        SyncLocalidadUseCase localidadUseCase = mock(SyncLocalidadUseCase.class);
        UbicacionDomicilioAdapter adapter = new UbicacionDomicilioAdapter(provinciaUseCase, localidadUseCase);

        adapter.sincronizarProvinciaYLocalidad(10, 5, 3);

        verify(provinciaUseCase).sync(10, 5);
        verify(localidadUseCase).sync(10, 5, 3);
    }
}
