package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.exception.ChequeraClaseException;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraClase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraPreuniv;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraClaseRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraPreunivRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraViewsUseCasesTest {

    @Mock
    private ChequeraClaseRepository claseRepository;
    @Mock
    private ChequeraPreunivRepository preunivRepository;

    @Test
    void chequeraClaseGradoUnicaDevuelveLaMasReciente() {
        var useCase = new ChequeraClaseUseCaseImpl(claseRepository);
        var clase = ChequeraClase.builder().chequeraId(1L).claseChequeraId(2).build();
        when(claseRepository.findTopByFacultadIdAndPersonaIdAndDocumentoIdAndClaseChequeraIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(
                1, new BigDecimal("100"), 2, 2, 37)).thenReturn(Optional.of(clase));
        assertThat(useCase.findChequeraGradoUnica(1, new BigDecimal("100"), 2, 37)).isSameAs(clase);
    }

    @Test
    void chequeraClaseInexistenteLanzaExcepcion() {
        var useCase = new ChequeraClaseUseCaseImpl(claseRepository);
        when(claseRepository.findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
                1, new BigDecimal("100"), 2, 37, List.of(1))).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoIdAndClaseChequeraIdIn(
                1, new BigDecimal("100"), 2, 37, List.of(1))).isInstanceOf(ChequeraClaseException.class);
    }

    @Test
    void preunivDelegaLasConsultasAlRepositorio() {
        var useCase = new ChequeraPreunivUseCaseImpl(preunivRepository);
        var dato = ChequeraPreuniv.builder().chequeraId(1L).personaKey("100.2").build();
        when(preunivRepository.findAllByFacultadIdAndLectivoId(1, 37)).thenReturn(List.of(dato));
        when(preunivRepository.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaKeyIn(
                1, 37, 2, List.of("100.2"))).thenReturn(List.of(dato));
        assertThat(useCase.findAllByFacultadIdAndLectivoId(1, 37)).containsExactly(dato);
        assertThat(useCase.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonakeyIn(
                1, 37, 2, List.of("100.2"))).containsExactly(dato);
    }
}
