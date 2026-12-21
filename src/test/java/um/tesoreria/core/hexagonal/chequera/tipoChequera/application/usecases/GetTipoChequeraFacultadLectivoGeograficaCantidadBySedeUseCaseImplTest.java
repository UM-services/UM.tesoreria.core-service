package um.tesoreria.core.hexagonal.chequera.tipoChequera.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraFacultadLectivoGeograficaCantidadRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCaseImplTest {

    @Test
    void delegatesSedeQuery() {
        TipoChequeraFacultadLectivoGeograficaCantidadRepository repository =
                mock(TipoChequeraFacultadLectivoGeograficaCantidadRepository.class);
        List<TipoChequeraFacultadLectivoGeograficaCantidad> expected = List.of(
                TipoChequeraFacultadLectivoGeograficaCantidad.builder().uniqueId("u").cantidad(3).build());
        when(repository.findAllByFacultadIdAndLectivoIdAndGeograficaId(1, 37, 2)).thenReturn(expected);

        assertThat(new GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCaseImpl(repository)
                .findAllBySede(1, 37, 2)).isSameAs(expected);
    }
}
