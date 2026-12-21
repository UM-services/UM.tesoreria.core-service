package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaPersonaRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChequeraCuotaPersonaUseCaseImplTest {

    @Mock
    private ChequeraCuotaPersonaRepository repository;

    @Test
    void buscaLaCuotaDeLaPersonaEnElMes() {
        var useCase = new ChequeraCuotaPersonaUseCaseImpl(repository);
        var cuota = ChequeraCuotaPersona.builder().chequeraCuotaId(7L).mes(12).anho(2026).build();
        when(repository.findTopByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(
                new BigDecimal("100"), 2, 1, 2026, 12)).thenReturn(Optional.of(cuota));
        assertThat(useCase.findByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(
                new BigDecimal("100"), 2, 1, 2026, 12)).contains(cuota);
    }
}
