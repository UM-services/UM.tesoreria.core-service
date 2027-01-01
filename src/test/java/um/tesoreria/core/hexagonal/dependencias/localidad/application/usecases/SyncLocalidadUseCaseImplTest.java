package um.tesoreria.core.hexagonal.dependencias.localidad.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.localidad.application.exception.LocalidadException;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadFacultadClient;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.ports.out.LocalidadRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SyncLocalidadUseCaseImplTest {

    private final LocalidadRepository repository = mock(LocalidadRepository.class);
    private final LocalidadFacultadClient client = mock(LocalidadFacultadClient.class);
    private final SyncLocalidadUseCaseImpl useCase = new SyncLocalidadUseCaseImpl(repository, client);

    @Test
    void noConsultaNiGuardaSiLaLocalidadYaExiste() {
        when(repository.findByFacultadIdAndProvinciaIdAndLocalidadId(1, 2, 3))
                .thenReturn(Optional.of(Localidad.builder().facultadId(1).provinciaId(2).localidadId(3).build()));

        useCase.sync(1, 2, 3);

        verify(client, never()).findByUnique(any(), any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void leeDeLaFacultadYGuardaSinUniqueIdSiFalta() {
        when(repository.findByFacultadIdAndProvinciaIdAndLocalidadId(1, 2, 3)).thenReturn(Optional.empty());
        Localidad externa = Localidad.builder().uniqueId(99L).facultadId(1).provinciaId(2)
                .localidadId(3).nombre("La Plata").build();
        when(client.findByUnique(1, 2, 3)).thenReturn(externa);

        useCase.sync(1, 2, 3);

        assertThat(externa.getUniqueId()).isNull();
        verify(repository).save(externa);
    }

    @Test
    void fallaSiLaFacultadNoDevuelveLaLocalidad() {
        when(repository.findByFacultadIdAndProvinciaIdAndLocalidadId(1, 2, 3)).thenReturn(Optional.empty());
        when(client.findByUnique(1, 2, 3)).thenReturn(null);

        assertThatThrownBy(() -> useCase.sync(1, 2, 3))
                .isInstanceOf(LocalidadException.class)
                .hasMessage("Cannot find Localidad 1/2/3");
    }
}
