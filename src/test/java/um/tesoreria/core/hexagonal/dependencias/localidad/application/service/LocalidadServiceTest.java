package um.tesoreria.core.hexagonal.dependencias.localidad.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.localidad.application.exception.LocalidadException;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.CreateLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLastLocalidadUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByNombreUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.FindLocalidadByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.in.GetLocalidadesByProvinciaUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class LocalidadServiceTest {

    private final GetLocalidadesByProvinciaUseCase getByProvincia = mock(GetLocalidadesByProvinciaUseCase.class);
    private final FindLocalidadByUniqueUseCase findUnique = mock(FindLocalidadByUniqueUseCase.class);
    private final FindLocalidadByNombreUseCase findNombre = mock(FindLocalidadByNombreUseCase.class);
    private final FindLastLocalidadUseCase findLast = mock(FindLastLocalidadUseCase.class);
    private final CreateLocalidadUseCase create = mock(CreateLocalidadUseCase.class);
    private final LocalidadService service = new LocalidadService(getByProvincia, findUnique, findNombre,
            findLast, create);

    @Test
    void buscaListaPorProvinciaYPorClaveONombre() {
        Localidad localidad = Localidad.builder().uniqueId(1L).facultadId(1).provinciaId(2)
                .localidadId(3).nombre("La Plata").build();
        when(getByProvincia.getByProvincia(1, 2)).thenReturn(List.of(localidad));
        when(findUnique.findByUnique(1, 2, 3)).thenReturn(Optional.of(localidad));
        when(findNombre.findByNombre(1, 2, "La Plata")).thenReturn(Optional.of(localidad));

        assertThat(service.findAllByProvinciaId(1, 2)).containsExactly(localidad);
        assertThat(service.findByUnique(1, 2, 3)).isSameAs(localidad);
        assertThat(service.findByNombre(1, 2, "La Plata")).isSameAs(localidad);
    }

    @Test
    void findLastDevuelveElValorPorDefectoLegacySiNoHayFilas() {
        when(findLast.findLast(1, 2)).thenReturn(Optional.empty());

        Localidad resultado = service.findLast(1, 2);

        assertThat(resultado.getUniqueId()).isNull();
        assertThat(resultado.getFacultadId()).isEqualTo(1);
        assertThat(resultado.getProvinciaId()).isEqualTo(2);
        assertThat(resultado.getLocalidadId()).isZero();
        assertThat(resultado.getNombre()).isEmpty();
    }

    @Test
    void propagaExcepcionesConMensajeLegacyYGuardaAltas() {
        when(findUnique.findByUnique(1, 2, 3)).thenReturn(Optional.empty());
        when(findNombre.findByNombre(1, 2, "X")).thenReturn(Optional.empty());
        Localidad nueva = Localidad.builder().facultadId(1).provinciaId(2).localidadId(3).nombre("Nueva").build();
        when(create.create(nueva)).thenReturn(nueva);

        assertThatThrownBy(() -> service.findByUnique(1, 2, 3))
                .isInstanceOf(LocalidadException.class)
                .hasMessage("Cannot find Localidad 1/2/3");
        assertThatThrownBy(() -> service.findByNombre(1, 2, "X"))
                .isInstanceOf(LocalidadException.class)
                .hasMessage("Cannot find Localidad 1/2/X");
        assertThat(service.add(nueva)).isSameAs(nueva);
    }
}
