package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecalcularBarrasUseCaseImplTest {

    private static final String CODIGO = "2550235902550312261003172501012202609518021095170315";

    @Mock
    private ChequeraCuotaRepository repository;
    @Mock
    private UpdateBarrasUseCase updateBarrasUseCase;

    private RecalcularBarrasUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new RecalcularBarrasUseCaseImpl(repository, updateBarrasUseCase);
    }

    @Test
    void recalculaElCodigoSinTocarFechasNiImportes() {
        ChequeraCuota cuota = cuota();
        when(repository.findByChequeraCuotaId(1L)).thenReturn(Optional.of(cuota));
        when(updateBarrasUseCase.calculateCodigoBarras(cuota)).thenReturn(CODIGO);
        when(repository.save(cuota)).thenReturn(cuota);

        ChequeraCuota resultado = useCase.recalcularBarras(1L);

        assertThat(resultado.getCodigoBarras()).isEqualTo(CODIGO);
        assertThat(resultado.getI2Of5()).isNotBlank();
        assertThat(resultado.getVencimiento1()).isEqualTo(cuota.getVencimiento1());
        assertThat(resultado.getImporte1()).isEqualByComparingTo("317250.00");
        verify(repository).save(cuota);
    }

    @Test
    void rechazaVencimientosIncoherentesSinRecalcular() {
        ChequeraCuota cuota = cuota();
        cuota.setVencimiento2(cuota.getVencimiento1().minusDays(1));
        when(repository.findByChequeraCuotaId(1L)).thenReturn(Optional.of(cuota));

        assertThatThrownBy(() -> useCase.recalcularBarras(1L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("2do vencimiento");
        verify(updateBarrasUseCase, never()).calculateCodigoBarras(any());
        verify(repository, never()).save(any());
    }

    private ChequeraCuota cuota() {
        return ChequeraCuota.builder()
                .chequeraCuotaId(1L)
                .facultadId(2).tipoChequeraId(359).chequeraSerieId(2550L).productoId(3)
                .alternativaId(1).cuotaId(10).mes(12).anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .importe1(new BigDecimal("317250.00"))
                .importe2(new BigDecimal("326767.50"))
                .importe3(new BigDecimal("336285.00"))
                .build();
    }

}
