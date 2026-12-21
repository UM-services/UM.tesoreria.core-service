package um.tesoreria.core.hexagonal.umhub.consulta.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UbicacionNombreAdapterTest {

    @Test
    void resuelveLosNombresPorPuertosPublicos() {
        FindProvinciaByUniqueUseCase provinciaUseCase = mock(FindProvinciaByUniqueUseCase.class);
        FindLocalidadByUniqueUseCase localidadUseCase = mock(FindLocalidadByUniqueUseCase.class);
        UbicacionNombreAdapter adapter = new UbicacionNombreAdapter(provinciaUseCase, localidadUseCase);
        when(provinciaUseCase.findByUnique(1, 2))
                .thenReturn(Optional.of(Provincia.builder().nombre("Buenos Aires").build()));
        when(localidadUseCase.findByUnique(1, 2, 3))
                .thenReturn(Optional.of(Localidad.builder().nombre("La Plata").build()));

        assertThat(adapter.findProvinciaNombre(1, 2)).contains("Buenos Aires");
        assertThat(adapter.findLocalidadNombre(1, 2, 3)).contains("La Plata");
    }
}
