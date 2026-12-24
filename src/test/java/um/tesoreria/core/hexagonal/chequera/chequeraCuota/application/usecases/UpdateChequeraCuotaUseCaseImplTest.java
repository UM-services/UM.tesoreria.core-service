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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateChequeraCuotaUseCaseImplTest {

    private static final String CODIGO_NUEVO = "2550235902550312261003172501012202609517021095170315";

    @Mock
    private ChequeraCuotaRepository repository;
    @Mock
    private UpdateBarrasUseCase updateBarrasUseCase;

    private UpdateChequeraCuotaUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new UpdateChequeraCuotaUseCaseImpl(repository, updateBarrasUseCase);
        when(repository.findByChequeraCuotaId(1L)).thenReturn(Optional.of(
                ChequeraCuota.builder().chequeraCuotaId(1L).build()));
        when(repository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void recalculaElCodigoDeBarrasAlActualizarImportes() {
        var request = cuotaConImportes().codigoBarras("codigo-viejo").build();
        when(updateBarrasUseCase.calculateCodigoBarras(any())).thenReturn(CODIGO_NUEVO);

        var actualizada = useCase.update(request, 1L);

        assertThat(actualizada.getCodigoBarras()).isEqualTo(CODIGO_NUEVO);
        assertThat(actualizada.getI2Of5()).isNotBlank();
        verify(updateBarrasUseCase).calculateCodigoBarras(any());
    }

    @Test
    void actualizaSoloVencimientosYRecalculaElCodigoDeBarras() {
        var actual = cuotaConImportes().chequeraCuotaId(1L).codigoBarras("codigo-viejo").build();
        when(repository.findByChequeraCuotaId(1L)).thenReturn(Optional.of(actual));
        when(updateBarrasUseCase.calculateCodigoBarras(any())).thenReturn(CODIGO_NUEVO);
        var venc1 = OffsetDateTime.parse("2027-01-10T00:00:00Z");
        var venc2 = OffsetDateTime.parse("2027-01-20T00:00:00Z");
        var venc3 = OffsetDateTime.parse("2027-01-30T00:00:00Z");

        useCase.updateVencimientos(1L, venc1, venc2, venc3);

        assertThat(actual.getVencimiento1()).isEqualTo(venc1);
        assertThat(actual.getVencimiento2()).isEqualTo(venc2);
        assertThat(actual.getVencimiento3()).isEqualTo(venc3);
        assertThat(actual.getCodigoBarras()).isEqualTo(CODIGO_NUEVO);
        verify(repository).save(actual);
    }

    @Test
    void noRecalculaSiLaCuotaNoTieneImportesOVencimientos() {
        var request = ChequeraCuota.builder()
                .chequeraCuotaId(1L)
                .codigoBarras("codigo-viejo")
                .build();

        var actualizada = useCase.update(request, 1L);

        assertThat(actualizada.getCodigoBarras()).isEqualTo("codigo-viejo");
        verify(updateBarrasUseCase, never()).calculateCodigoBarras(any());
    }

    private ChequeraCuota.ChequeraCuotaBuilder cuotaConImportes() {
        return ChequeraCuota.builder()
                .chequeraCuotaId(1L)
                .facultadId(2)
                .tipoChequeraId(359)
                .chequeraSerieId(2550L)
                .productoId(3)
                .alternativaId(1)
                .cuotaId(10)
                .mes(12)
                .anho(2026)
                .vencimiento1(OffsetDateTime.parse("2026-12-10T00:00:00Z"))
                .vencimiento2(OffsetDateTime.parse("2026-12-31T00:00:00Z"))
                .vencimiento3(OffsetDateTime.parse("2027-01-31T00:00:00Z"))
                .importe1(new BigDecimal("317250.0000"))
                .importe2(new BigDecimal("326767.5000"))
                .importe3(new BigDecimal("336285.0000"));
    }

}
