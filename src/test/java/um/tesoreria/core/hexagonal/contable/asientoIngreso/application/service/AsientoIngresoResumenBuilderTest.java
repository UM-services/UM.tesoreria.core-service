package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoRegistro;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoResumen;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.CuentaIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.MovimientoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.AsientoIngresoGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AsientoIngresoResumenBuilderTest {

    private static final OffsetDateTime FECHA = OffsetDateTime.of(2026, 11, 17, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock AsientoIngresoGateway gateway;
    @Mock AsientoIngresoCatalogo catalogo;

    @InjectMocks AsientoIngresoResumenBuilder builder;

    @Test
    void sinRegistroDevuelveTotalesEnCeroYNoExiste() {
        when(catalogo.tipoPagoNombre(3)).thenReturn("Efectivo");

        AsientoIngresoResumen resumen = builder.build(FECHA, 3, null);

        assertThat(resumen.isExiste()).isFalse();
        assertThat(resumen.getTotalDebe()).isEqualByComparingTo("0");
        assertThat(resumen.getTotalHaber()).isEqualByComparingTo("0");
        assertThat(resumen.isCuadra()).isTrue();
        assertThat(resumen.getLineas()).isEmpty();
    }

    @Test
    void completaNombresPorLoteCuandoLaEntidadNoTraeLaAsociacion() {
        when(catalogo.tipoPagoNombre(3)).thenReturn("Efectivo");
        when(gateway.findMovimientos(FECHA, 7, 0, 2)).thenReturn(List.of(
                MovimientoIngreso.builder()
                        .numeroCuenta(new BigDecimal("11100000001"))
                        .debita((byte) 1)
                        .comprobanteId(3)
                        .importe(new BigDecimal("100.00"))
                        .build()));
        when(gateway.findCuentas(List.of(new BigDecimal("11100000001"))))
                .thenReturn(List.of(new CuentaIngreso(new BigDecimal("11100000001"), "Caja")));
        when(gateway.findAsiento(FECHA, 7))
                .thenReturn(Optional.of(new AsientoIngresoAsiento(1L, "Asiento Ingreso")));

        AsientoIngresoResumen resumen = builder.build(FECHA, 3,
                AsientoIngresoRegistro.builder().fechaContable(FECHA).tipoPagoId(3).ordenContable(7).build());

        assertThat(resumen.getLineas()).extracting("nombreCuenta").containsExactly("Caja");
    }

    @Test
    void sumaDebeYHaberYOrdenaDesdeElCore() {
        when(catalogo.tipoPagoNombre(3)).thenReturn("Efectivo");
        when(gateway.findMovimientos(FECHA, 7, 0, 2)).thenReturn(List.of(
                linea("11100000001", "Caja", (byte) 1, "100.00"),
                linea("41100000003", "Matrícula", (byte) 0, "60.00"),
                linea("41100000004", "Otro ingreso", (byte) 0, "40.00")));
        when(gateway.findAsiento(FECHA, 7))
                .thenReturn(Optional.of(new AsientoIngresoAsiento(1L, "Asiento Ingreso")));

        AsientoIngresoResumen resumen = builder.build(FECHA, 3,
                AsientoIngresoRegistro.builder().fechaContable(FECHA).tipoPagoId(3).ordenContable(7).build());

        assertThat(resumen.isExiste()).isTrue();
        assertThat(resumen.getOrdenContable()).isEqualTo(7);
        assertThat(resumen.getTotalDebe()).isEqualByComparingTo("100.00");
        assertThat(resumen.getTotalHaber()).isEqualByComparingTo("100.00");
        assertThat(resumen.isCuadra()).isTrue();
        assertThat(resumen.getLineas()).extracting("nombreCuenta")
                .containsExactly("Caja", "Matrícula", "Otro ingreso");
    }

    @Test
    void ignoraLineasDeOtroComprobanteEnElMismoOrden() {
        when(catalogo.tipoPagoNombre(3)).thenReturn("Efectivo");
        when(gateway.findMovimientos(FECHA, 7, 0, 2)).thenReturn(List.of(
                linea("11100000001", "Caja", (byte) 1, "100.00"),
                MovimientoIngreso.builder()
                        .numeroCuenta(new BigDecimal("20101090099"))
                        .debita((byte) 1)
                        .comprobanteId(6)
                        .importe(new BigDecimal("4707.67"))
                        .build()));
        when(gateway.findAsiento(FECHA, 7))
                .thenReturn(Optional.of(new AsientoIngresoAsiento(1L, "Asiento Ingreso")));

        AsientoIngresoResumen resumen = builder.build(FECHA, 3,
                AsientoIngresoRegistro.builder().fechaContable(FECHA).tipoPagoId(3).ordenContable(7).build());

        assertThat(resumen.getLineas()).hasSize(1);
        assertThat(resumen.getTotalDebe()).isEqualByComparingTo("100.00");
    }

    private static MovimientoIngreso linea(String numero, String nombre, byte debita, String importe) {
        return MovimientoIngreso.builder()
                .numeroCuenta(new BigDecimal(numero))
                .cuentaNombre(nombre)
                .debita(debita)
                .comprobanteId(3)
                .importe(new BigDecimal(importe))
                .build();
    }

}
