package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorNombre;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetNombresByProveedorIdsUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoOrdenPagoByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.SearchProveedorMovimientosOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.UpdateProveedorMovimientoOrdenPagoDatosUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.GetEjercicioByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDatos;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoFiltro;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoResumen;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.GetValorMovimientosByIdInUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class OrdenPagoConsultaGatewayAdapterTest {

    private GetEjercicioByIdUseCase getEjercicio;
    private SearchProveedorMovimientosOrdenPagoUseCase searchMovimientos;
    private GetProveedorMovimientoOrdenPagoByIdUseCase getMovimiento;
    private UpdateProveedorMovimientoOrdenPagoDatosUseCase updateMovimiento;
    private GetProveedorValoresByProveedorMovimientoIdsUseCase getProveedorValores;
    private GetValorMovimientosByIdInUseCase getValorMovimientos;
    private GetNombresByProveedorIdsUseCase getNombresProveedores;
    private OrdenPagoConsultaGatewayAdapter adapter;

    @BeforeEach
    void setUp() {
        getEjercicio = mock(GetEjercicioByIdUseCase.class);
        searchMovimientos = mock(SearchProveedorMovimientosOrdenPagoUseCase.class);
        getMovimiento = mock(GetProveedorMovimientoOrdenPagoByIdUseCase.class);
        updateMovimiento = mock(UpdateProveedorMovimientoOrdenPagoDatosUseCase.class);
        getProveedorValores = mock(GetProveedorValoresByProveedorMovimientoIdsUseCase.class);
        getValorMovimientos = mock(GetValorMovimientosByIdInUseCase.class);
        getNombresProveedores = mock(GetNombresByProveedorIdsUseCase.class);
        adapter = new OrdenPagoConsultaGatewayAdapter(
                getEjercicio, searchMovimientos, getMovimiento, updateMovimiento,
                getProveedorValores, getValorMovimientos, getNombresProveedores);
    }

    private static Ejercicio ejercicio2025() {
        return Ejercicio.builder()
                .ejercicioId(2025)
                .fechaInicio(LocalDate.of(2025, 1, 1))
                .fechaFinal(LocalDate.of(2025, 12, 31))
                .build();
    }

    private static ProveedorMovimientoOrdenPago movimiento(Long id, Integer prefijo, Long numero,
                                                          Integer proveedorId, String beneficiario,
                                                          String concepto, OffsetDateTime fecha,
                                                          OffsetDateTime anulada, Integer geografica) {
        return new ProveedorMovimientoOrdenPago(id, prefijo, numero, proveedorId, beneficiario, concepto,
                fecha, new BigDecimal("1500.00"), anulada, geografica);
    }

    private static ValorMovimiento valor(Long id, Long numero, String titular) {
        return new ValorMovimiento(id, 2, null, numero, null, null, new BigDecimal("1500.00"),
                "Emitido", titular, "", 0L, null, null, "");
    }

    @Test
    void searchTraduceFiltrosYMapeaRazonSocial() {
        var fecha = OffsetDateTime.of(2025, 3, 4, 0, 0, 0, 0, ZoneOffset.UTC);
        var anulada = OffsetDateTime.of(2025, 3, 5, 0, 0, 0, 0, ZoneOffset.UTC);
        when(getEjercicio.getEjercicioById(2025)).thenReturn(Optional.of(ejercicio2025()));
        when(searchMovimientos.search(new SearchProveedorMovimientosOrdenPagoUseCase.Request(
                OffsetDateTime.parse("2025-01-01T00:00:00Z"),
                OffsetDateTime.parse("2025-12-31T00:00:00Z"),
                OffsetDateTime.parse("2025-03-01T00:00:00Z"),
                OffsetDateTime.parse("2025-04-01T00:00:00Z"),
                null, null))).thenReturn(List.of(
                movimiento(102L, 2025, 11L, 4, "Personal", "Sueldos marzo", fecha.plusDays(6), anulada, 2),
                movimiento(101L, 2025, 10L, 3, "Luz del Sur SA", "Pago de luz", fecha, null, 1)));
        when(getProveedorValores.getProveedorValores(List.of(102L, 101L))).thenReturn(List.of(
                new ProveedorValor(1L, 102L, 1, 1002L),
                new ProveedorValor(2L, 101L, 1, 1001L)));
        when(getValorMovimientos.getValorMovimientos(List.of(1002L, 1001L))).thenReturn(List.of(
                valor(1002L, 556L, "Banco Nación"),
                valor(1001L, 555L, "Luz del Sur SA")));
        when(getNombresProveedores.getNombresByProveedorIds(List.of(4, 3))).thenReturn(List.of(
                new ProveedorNombre(4, "Personal", null),
                new ProveedorNombre(3, "Luz del Sur SA", null)));

        List<OrdenPagoResumen> resultado = adapter.search(new OrdenPagoFiltro(2025, null,
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 3, 31), null, null, null));

        assertThat(resultado).hasSize(2);
        assertThat(resultado.getFirst().proveedorMovimientoId()).isEqualTo(102L);
        assertThat(resultado.getFirst().proveedor()).isEqualTo("Personal");
        assertThat(resultado.getFirst().anulada()).isTrue();
        assertThat(resultado.getLast().proveedor()).isEqualTo("Luz del Sur SA");
        assertThat(resultado.getLast().anulada()).isFalse();
    }

    @Test
    void searchExigeValorYRespetaLaSemanticaDeNumeroYTexto() {
        when(getEjercicio.getEjercicioById(2025)).thenReturn(Optional.of(ejercicio2025()));
        var fecha = OffsetDateTime.of(2025, 3, 4, 0, 0, 0, 0, ZoneOffset.UTC);
        when(searchMovimientos.search(new SearchProveedorMovimientosOrdenPagoUseCase.Request(
                OffsetDateTime.parse("2025-01-01T00:00:00Z"),
                OffsetDateTime.parse("2025-12-31T00:00:00Z"),
                null, null, null, null))).thenReturn(List.of(
                movimiento(1L, 2025, 10L, 3, "Benef", "Pago", fecha, null, 1),
                movimiento(2L, 2025, 11L, 3, "Benef", "Pago", fecha, null, 1),
                movimiento(3L, 2025, 12L, 3, "Luz", "Pago", fecha, null, 1),
                movimiento(4L, 2025, 13L, 3, "Benef", "Pago", fecha, null, 1),
                movimiento(5L, 2025, 14L, 3, "Benef", "Pago", fecha, null, 1)));
        when(getProveedorValores.getProveedorValores(List.of(1L, 2L, 3L, 4L, 5L))).thenReturn(List.of(
                new ProveedorValor(1L, 1L, 1, 101L),
                new ProveedorValor(2L, 2L, 1, 102L),
                new ProveedorValor(3L, 3L, 1, 103L),
                new ProveedorValor(4L, 4L, 1, 104L),
                new ProveedorValor(5L, 4L, 2, 105L)));
        when(getValorMovimientos.getValorMovimientos(List.of(101L, 102L, 103L, 104L, 105L))).thenReturn(List.of(
                valor(101L, 555L, "Luz"),
                valor(102L, 555L, "Otro"),
                valor(103L, 555L, "Otro"),
                valor(104L, 555L, "Otro"),
                valor(105L, 999L, "Luz")));
        when(getNombresProveedores.getNombresByProveedorIds(List.of(3))).thenReturn(List.of(
                new ProveedorNombre(3, "Proveedor SA", null)));

        List<OrdenPagoResumen> resultado = adapter.search(new OrdenPagoFiltro(2025, null, null,
                null, 555L, "luz", null));

        assertThat(resultado).extracting(OrdenPagoResumen::proveedorMovimientoId).containsExactly(1L, 3L);
    }

    @Test
    void searchSinEjercicioDevuelveVacioSinConsultar() {
        when(getEjercicio.getEjercicioById(2025)).thenReturn(Optional.empty());

        assertThat(adapter.search(new OrdenPagoFiltro(2025, null, null, null, null, null, null))).isEmpty();
        verifyNoInteractions(searchMovimientos);
    }

    @Test
    void findOrdenPagoSoloDevuelveComprobanteSeisPorElPuertoDelDuenio() {
        var fecha = OffsetDateTime.of(2025, 3, 4, 0, 0, 0, 0, ZoneOffset.UTC);
        when(getMovimiento.getProveedorMovimientoOrdenPagoById(101L)).thenReturn(Optional.of(
                movimiento(101L, 2025, 10L, 3, "Luz del Sur SA", "Pago de luz", fecha, null, 1)));
        when(getNombresProveedores.getNombresByProveedorIds(List.of(3))).thenReturn(List.of(
                new ProveedorNombre(3, "Luz del Sur SA", null)));

        var resultado = adapter.findOrdenPago(101L);

        assertThat(resultado).isPresent();
        assertThat(resultado.get().proveedor()).isEqualTo("Luz del Sur SA");
        assertThat(adapter.findOrdenPago(104L)).isEmpty();
        verify(getMovimiento).getProveedorMovimientoOrdenPagoById(101L);
        verify(getMovimiento).getProveedorMovimientoOrdenPagoById(104L);
    }

    @Test
    void updateDatosDevuelveLaOrdenActualizadaOExcepcionSiNoExiste() {
        var fecha = OffsetDateTime.of(2025, 3, 4, 0, 0, 0, 0, ZoneOffset.UTC);
        when(updateMovimiento.updateDatos(10L, "Nuevo", "Otro concepto")).thenReturn(Optional.of(
                movimiento(10L, 2025, 15L, 3, "Nuevo", "Otro concepto", fecha, null, 1)));
        when(getNombresProveedores.getNombresByProveedorIds(List.of(3))).thenReturn(List.of(
                new ProveedorNombre(3, "Proveedor SA", null)));
        when(updateMovimiento.updateDatos(99L, "Nuevo", "Otro")).thenReturn(Optional.empty());

        OrdenPagoResumen resultado = adapter.updateDatos(10L, new OrdenPagoDatos("Nuevo", "Otro concepto"));

        assertThat(resultado.nombreBeneficiario()).isEqualTo("Nuevo");
        assertThat(resultado.concepto()).isEqualTo("Otro concepto");
        assertThat(resultado.proveedor()).isEqualTo("Proveedor SA");
        assertThatThrownBy(() -> adapter.updateDatos(99L, new OrdenPagoDatos("Nuevo", "Otro")))
                .isInstanceOf(OrdenPagoException.class);
    }
}
