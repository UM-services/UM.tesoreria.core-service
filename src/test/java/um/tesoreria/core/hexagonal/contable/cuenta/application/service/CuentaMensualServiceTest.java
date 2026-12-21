package um.tesoreria.core.hexagonal.contable.cuenta.application.service;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.out.CuentaMensualRepository;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CuentaMensualServiceTest {
    @Test
    void consultaLosRangosLegacyDeIngresosGastosYBienesUso() {
        CuentaMensualRepository repository = mock(CuentaMensualRepository.class);
        when(repository.findAllByAnhoAndMesAndCuentaBetween(2026, 4, new BigDecimal("30000000000"),
                new BigDecimal("39999999999"))).thenReturn(List.of());
        when(repository.findAllByAnhoAndMesAndCuentaBetween(2026, 4, new BigDecimal("40000000000"),
                new BigDecimal("49999999999"))).thenReturn(List.of());
        when(repository.findAllByAnhoAndMesAndCuentaBetween(2026, 4, new BigDecimal("10400000000"),
                new BigDecimal("10499999999"))).thenReturn(List.of());
        CuentaMensualService service = new CuentaMensualService(repository);

        assertThat(service.findIngresosByMes(2026, 4)).isEmpty();
        assertThat(service.findGastosByMes(2026, 4)).isEmpty();
        assertThat(service.findBienesUsoByMes(2026, 4)).isEmpty();
    }
}
