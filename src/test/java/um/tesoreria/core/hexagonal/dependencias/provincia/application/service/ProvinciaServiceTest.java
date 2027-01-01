package um.tesoreria.core.hexagonal.dependencias.provincia.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.provincia.application.exception.ProvinciaException;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.CreateProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindLastProvinciaUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByNombreUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.GetProvinciasByFacultadIdUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProvinciaServiceTest {

    private final GetProvinciasByFacultadIdUseCase getByFacultad = mock(GetProvinciasByFacultadIdUseCase.class);
    private final FindProvinciaByUniqueIdUseCase findUniqueId = mock(FindProvinciaByUniqueIdUseCase.class);
    private final FindProvinciaByUniqueUseCase findUnique = mock(FindProvinciaByUniqueUseCase.class);
    private final FindProvinciaByNombreUseCase findNombre = mock(FindProvinciaByNombreUseCase.class);
    private final FindLastProvinciaUseCase findLast = mock(FindLastProvinciaUseCase.class);
    private final CreateProvinciaUseCase create = mock(CreateProvinciaUseCase.class);
    private final ProvinciaService service = new ProvinciaService(getByFacultad, findUniqueId, findUnique,
            findNombre, findLast, create);

    @Test
    void buscaPorUniqueIdYUnique() {
        Provincia provincia = Provincia.builder().uniqueId(1L).facultadId(10).provinciaId(5)
                .nombre("Buenos Aires").codigosantander(7).build();
        when(findUniqueId.findByUniqueId(1L)).thenReturn(Optional.of(provincia));
        when(findUnique.findByUnique(10, 5)).thenReturn(Optional.of(provincia));

        assertThat(service.findByUniqueId(1L)).isSameAs(provincia);
        assertThat(service.findByUnique(10, 5)).isSameAs(provincia);
    }

    @Test
    void findLastDevuelveProvinciaVaciaSiNoExiste() {
        when(findLast.findLastByFacultadId(10)).thenReturn(Optional.empty());

        Provincia resultado = service.findLastByFacultadId(10);

        assertThat(resultado.getUniqueId()).isNull();
        assertThat(resultado.getFacultadId()).isEqualTo(10);
        assertThat(resultado.getProvinciaId()).isZero();
        assertThat(resultado.getNombre()).isEmpty();
        assertThat(resultado.getCodigosantander()).isNull();
    }

    @Test
    void propagaErroresConMensajesLegacy() {
        when(findUniqueId.findByUniqueId(1L)).thenReturn(Optional.empty());
        when(findUnique.findByUnique(10, 5)).thenReturn(Optional.empty());
        when(findNombre.findByNombre(10, "X")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByUniqueId(1L))
                .isInstanceOf(ProvinciaException.class).hasMessage("Cannot find Provincia 1");
        assertThatThrownBy(() -> service.findByUnique(10, 5))
                .isInstanceOf(ProvinciaException.class).hasMessage("Cannot find Provincia 10/5");
        assertThatThrownBy(() -> service.findByNombre(10, "X"))
                .isInstanceOf(ProvinciaException.class).hasMessage("Cannot find Provincia 10/X");
    }
}
