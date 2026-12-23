package um.tesoreria.core.hexagonal.dependencias.provincia.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.dependencias.provincia.application.exception.ProvinciaException;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.model.Provincia;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaFacultadClient;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.out.ProvinciaRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SyncProvinciaUseCaseImplTest {

    private final ProvinciaRepository repository = mock(ProvinciaRepository.class);
    private final ProvinciaFacultadClient client = mock(ProvinciaFacultadClient.class);
    private final SyncProvinciaUseCaseImpl useCase = new SyncProvinciaUseCaseImpl(repository, client);

    @Test
    void noConsultaNiGuardaSiLaProvinciaYaExiste() {
        when(repository.findByFacultadIdAndProvinciaId(1, 2))
                .thenReturn(Optional.of(Provincia.builder().facultadId(1).provinciaId(2).build()));

        useCase.sync(1, 2);

        verify(client, never()).findByUnique(any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void leeDeLaFacultadYGuardaSinUniqueIdSiFalta() {
        when(repository.findByFacultadIdAndProvinciaId(1, 2)).thenReturn(Optional.empty());
        Provincia externa = Provincia.builder().uniqueId(99L).facultadId(1).provinciaId(2)
                .nombre("Buenos Aires").codigosantander(7).build();
        when(client.findByUnique(1, 2)).thenReturn(externa);

        useCase.sync(1, 2);

        assertThat(externa.getUniqueId()).isNull();
        verify(repository).save(externa);
    }

    @Test
    void fallaSiLaFacultadNoDevuelveLaProvincia() {
        when(repository.findByFacultadIdAndProvinciaId(1, 2)).thenReturn(Optional.empty());
        when(client.findByUnique(1, 2)).thenReturn(null);

        assertThatThrownBy(() -> useCase.sync(1, 2))
                .isInstanceOf(ProvinciaException.class)
                .hasMessage("Cannot find Provincia 1/2");
    }
}
