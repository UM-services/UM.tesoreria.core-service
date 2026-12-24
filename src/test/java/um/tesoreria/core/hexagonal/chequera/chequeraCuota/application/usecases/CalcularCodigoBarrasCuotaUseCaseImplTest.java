package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.UpdateBarrasUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.CalcularCodigoBarrasCuotaUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CalcularCodigoBarrasCuotaUseCaseImplTest {

    private final UpdateBarrasUseCase updateBarrasUseCase = mock(UpdateBarrasUseCase.class);
    private final CalcularCodigoBarrasCuotaUseCaseImpl useCase = new CalcularCodigoBarrasCuotaUseCaseImpl(updateBarrasUseCase);

    @Test
    void calculaElCodigoConLosCamposEscalaresDeLaCuota() {
        when(updateBarrasUseCase.calculateCodigoBarras(any())).thenReturn("25514038");

        var resultado = useCase.calcular(new CalcularCodigoBarrasCuotaUseCase.Solicitud(
                14, 38, 5L, 2, 4, 2026, 3, BigDecimal.TEN, BigDecimal.valueOf(11), BigDecimal.valueOf(12),
                OffsetDateTime.parse("2026-04-01T00:00:00Z"), OffsetDateTime.parse("2026-04-10T00:00:00Z"),
                OffsetDateTime.parse("2026-04-20T00:00:00Z")));

        assertThat(resultado.codigoBarras()).isEqualTo("25514038");
        assertThat(resultado.vencimiento1()).isEqualTo(OffsetDateTime.parse("2026-04-01T00:00:00Z"));
        assertThat(resultado.vencimiento3()).isEqualTo(OffsetDateTime.parse("2026-04-20T00:00:00Z"));
    }
}
