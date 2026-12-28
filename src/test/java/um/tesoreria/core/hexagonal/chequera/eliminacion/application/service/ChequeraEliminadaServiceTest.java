package um.tesoreria.core.hexagonal.chequera.eliminacion.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraEliminadaException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.CreateChequeraEliminadaUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.GetChequeraEliminadaByUniqueUseCase;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChequeraEliminadaServiceTest {

    private final GetChequeraEliminadaByUniqueUseCase findByUnique =
            mock(GetChequeraEliminadaByUniqueUseCase.class);
    private final CreateChequeraEliminadaUseCase create = mock(CreateChequeraEliminadaUseCase.class);
    private final ChequeraEliminadaService service = new ChequeraEliminadaService(findByUnique, create);

    @Test
    void findByUniqueReturnsExistingOrThrowsDomainException() {
        ChequeraEliminada expected = ChequeraEliminada.builder().chequeraEliminadaId(1L).build();
        when(findByUnique.findByUnique(1, 2, 3L)).thenReturn(Optional.of(expected));
        when(findByUnique.findByUnique(4, 5, 6L)).thenReturn(Optional.empty());

        assertThat(service.findByUnique(1, 2, 3L)).isSameAs(expected);
        assertThatThrownBy(() -> service.findByUnique(4, 5, 6L))
                .isInstanceOf(ChequeraEliminadaException.class)
                .hasMessage("Cannot find ChequeraEliminada 4/5/6");
    }

    @Test
    void addDelegatesCreate() {
        ChequeraEliminada input = ChequeraEliminada.builder().facultadId(1).build();
        ChequeraEliminada saved = ChequeraEliminada.builder().chequeraEliminadaId(9L).facultadId(1).build();
        when(create.createChequeraEliminada(input)).thenReturn(saved);

        assertThat(service.add(input)).isSameAs(saved);
        verify(create).createChequeraEliminada(input);
    }
}
