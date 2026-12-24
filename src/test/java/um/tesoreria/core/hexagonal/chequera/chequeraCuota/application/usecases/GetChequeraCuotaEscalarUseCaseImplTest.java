package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GetChequeraCuotaEscalarUseCaseImplTest {

    private final ChequeraCuotaRepository repository = mock(ChequeraCuotaRepository.class);
    private final GetChequeraCuotaEscalarUseCaseImpl useCase = new GetChequeraCuotaEscalarUseCaseImpl(repository);

    @Test
    void delegaLaLecturaEscalarPorId() {
        var cuota = ChequeraCuota.builder().chequeraCuotaId(7L).build();
        when(repository.findByChequeraCuotaIdEscalar(7L)).thenReturn(Optional.of(cuota));

        assertThat(useCase.getById(7L)).containsSame(cuota);
    }

    @Test
    void devuelveListaVaciaSinConsultarSiNoHayIds() {
        assertThat(useCase.getByIds(List.of())).isEmpty();
        assertThat(useCase.getByIds(null)).isEmpty();

        verify(repository, never()).findAllByIdEscalar(org.mockito.ArgumentMatchers.anyList());
    }

    @Test
    void delegaLaLecturaEscalarEnLote() {
        var cuotas = List.of(ChequeraCuota.builder().chequeraCuotaId(1L).build(),
                ChequeraCuota.builder().chequeraCuotaId(2L).build());
        when(repository.findAllByIdEscalar(List.of(1L, 2L))).thenReturn(cuotas);

        assertThat(useCase.getByIds(List.of(1L, 2L))).isSameAs(cuotas);
    }

}
