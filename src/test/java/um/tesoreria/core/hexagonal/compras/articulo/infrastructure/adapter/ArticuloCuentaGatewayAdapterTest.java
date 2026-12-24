package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ArticuloCuentaGatewayAdapterTest {

    private final GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase =
            mock(GetCuentaByNumeroCuentaUseCase.class);
    private final GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase =
            mock(GetCuentasByNumeroCuentaInUseCase.class);
    private final ArticuloCuentaGatewayAdapter adapter =
            new ArticuloCuentaGatewayAdapter(getCuentaByNumeroCuentaUseCase, getCuentasByNumeroCuentaInUseCase);

    @Test
    void mapeaUnaCuentaConTodosSusCampos() {
        var numeroCuenta = new BigDecimal("10401980001");
        var cuenta = Cuenta.builder()
                .numeroCuenta(numeroCuenta)
                .nombre("Cuenta")
                .integradora((byte) 1)
                .grado(5)
                .grado1(new BigDecimal("10000000000"))
                .grado2(new BigDecimal("10400000000"))
                .grado3(new BigDecimal("10401000000"))
                .grado4(new BigDecimal("10401980000"))
                .geograficaId(3)
                .fechaBloqueo(OffsetDateTime.parse("2026-01-02T03:04:05Z"))
                .visible((byte) 1)
                .cuentaContableId(77L)
                .created(LocalDateTime.of(2020, 1, 2, 3, 4, 5))
                .updated(LocalDateTime.of(2026, 1, 2, 3, 4, 5))
                .build();
        when(getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(numeroCuenta))
                .thenReturn(Optional.of(cuenta));

        ArticuloCuenta result = adapter.findByNumeroCuenta(numeroCuenta).orElseThrow();

        assertThat(result.getNumeroCuenta()).isEqualByComparingTo(numeroCuenta);
        assertThat(result.getNombre()).isEqualTo("Cuenta");
        assertThat(result.getIntegradora()).isEqualTo((byte) 1);
        assertThat(result.getGrado()).isEqualTo(5);
        assertThat(result.getGrado1()).isEqualByComparingTo("10000000000");
        assertThat(result.getGrado4()).isEqualByComparingTo("10401980000");
        assertThat(result.getGeograficaId()).isEqualTo(3);
        assertThat(result.getFechaBloqueo()).isEqualTo(OffsetDateTime.parse("2026-01-02T03:04:05Z"));
        assertThat(result.getVisible()).isEqualTo((byte) 1);
        assertThat(result.getCuentaContableId()).isEqualTo(77L);
        assertThat(result.getCreated()).isEqualTo(LocalDateTime.of(2020, 1, 2, 3, 4, 5));
        assertThat(result.getUpdated()).isEqualTo(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
    }

    @Test
    void nuloOVacioNoConsulta() {
        assertThat(adapter.findByNumeroCuenta(null)).isEmpty();
        assertThat(adapter.findByNumerosCuenta(List.of())).isEmpty();
        verifyNoInteractions(getCuentaByNumeroCuentaUseCase, getCuentasByNumeroCuentaInUseCase);
    }

    @Test
    void mapeaEnLotePorNumeroDeCuenta() {
        var c1 = Cuenta.builder().numeroCuenta(new BigDecimal("1")).nombre("Uno").build();
        var c2 = Cuenta.builder().numeroCuenta(new BigDecimal("2")).nombre("Dos").build();
        when(getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(List.of(c1.getNumeroCuenta(),
                c2.getNumeroCuenta()))).thenReturn(List.of(c1, c2));

        var result = adapter.findByNumerosCuenta(List.of(c1.getNumeroCuenta(), c2.getNumeroCuenta()));

        assertThat(result).containsKeys(c1.getNumeroCuenta(), c2.getNumeroCuenta());
        assertThat(result.get(c1.getNumeroCuenta()).getNombre()).isEqualTo("Uno");
        assertThat(result.get(c2.getNumeroCuenta()).getNombre()).isEqualTo("Dos");
    }

    @Test
    void siLaCuentaNoExisteDevuelveVacio() {
        when(getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(new BigDecimal("9")))
                .thenReturn(Optional.empty());

        assertThat(adapter.findByNumeroCuenta(new BigDecimal("9"))).isEmpty();
    }
}
