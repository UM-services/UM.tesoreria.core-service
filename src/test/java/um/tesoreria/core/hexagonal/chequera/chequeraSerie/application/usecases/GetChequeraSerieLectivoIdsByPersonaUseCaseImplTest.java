package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetChequeraSerieLectivoIdsByPersonaUseCaseImplTest {

    @Mock
    private ChequeraSerieRepository repository;

    @Test
    void devuelveLosLectivosDeLasChequerasDeLaPersona() {
        var personaId = new BigDecimal("31432494");
        when(repository.findAllByPersonaIdAndDocumentoId(personaId, 1, null))
                .thenReturn(List.of(
                        ChequeraSerie.builder().lectivoId(14).build(),
                        ChequeraSerie.builder().lectivoId(12).build()));

        var useCase = new GetChequeraSerieLectivoIdsByPersonaUseCaseImpl(repository);

        assertThat(useCase.findAllLectivoIdsByPersona(personaId, 1)).containsExactly(14, 12);
    }

}
