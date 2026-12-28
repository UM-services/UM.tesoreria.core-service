package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.exception.ChequeraAlternativaException;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.DeleteAllChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByChequeraWithoutAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.GetChequeraAlternativaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SaveAllChequeraAlternativaUseCase;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChequeraAlternativaServiceTest {

    private final GetChequeraAlternativaByChequeraUseCase byChequera = mock(GetChequeraAlternativaByChequeraUseCase.class);
    private final GetChequeraAlternativaByChequeraWithoutAlternativaUseCase byChequeraSinAlt =
            mock(GetChequeraAlternativaByChequeraWithoutAlternativaUseCase.class);
    private final GetChequeraAlternativaByUniqueUseCase byUnique = mock(GetChequeraAlternativaByUniqueUseCase.class);
    private final SaveAllChequeraAlternativaUseCase saveAll = mock(SaveAllChequeraAlternativaUseCase.class);
    private final DeleteAllChequeraAlternativaUseCase deleteAll = mock(DeleteAllChequeraAlternativaUseCase.class);
    private final ChequeraAlternativaService service =
            new ChequeraAlternativaService(byChequera, byChequeraSinAlt, byUnique, saveAll, deleteAll);

    @Test
    void findQueriesPreserveSignatures() {
        ChequeraAlternativa alt = ChequeraAlternativa.builder().chequeraAlternativaId(1L)
                .facultadId(1).tipoChequeraId(2).chequeraSerieId(3L).productoId(4).alternativaId(5)
                .titulo("Materia").cuotas(1).build();
        when(byChequera.getChequeraAlternativaByChequera(1, 2, 3L, 5)).thenReturn(List.of(alt));
        when(byChequeraSinAlt.getChequeraAlternativaByChequeraWithoutAlternativa(1, 2, 3L)).thenReturn(List.of(alt));
        when(byUnique.getChequeraAlternativaByUnique(1, 2, 3L, 4, 5)).thenReturn(Optional.of(alt));

        assertThat(service.findAllByChequera(1, 2, 3L, 5)).containsExactly(alt);
        assertThat(service.findAllByChequera(1, 2, 3L)).containsExactly(alt);
        assertThat(service.findByUnique(1, 2, 3L, 4, 5)).isSameAs(alt);
    }

    @Test
    void findByUniqueThrowsDomainException() {
        when(byUnique.getChequeraAlternativaByUnique(1, 2, 3L, 4, 5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByUnique(1, 2, 3L, 4, 5))
                .isInstanceOf(ChequeraAlternativaException.class)
                .hasMessage("Cannot find ChequeraAlternativa 1/2/3/4/5");
    }

    @Test
    void delegatesSaveAndDelete() {
        List<ChequeraAlternativa> list = List.of(ChequeraAlternativa.builder().chequeraAlternativaId(1L).build());
        when(saveAll.saveAllChequeraAlternativa(list)).thenReturn(list);

        assertThat(service.saveAll(list)).isSameAs(list);
        service.deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId(1, 2, 3L);

        verify(deleteAll).deleteAllChequeraAlternativa(1, 2, 3L);
    }
}
