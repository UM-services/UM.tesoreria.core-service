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
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValorReferencia;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdsUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.SearchValorMovimientoIdsUseCase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.argThat;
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
    private SearchValorMovimientoIdsUseCase searchValores;
    private GetNombresByProveedorIdsUseCase getNombresProveedores;
    private OrdenPagoConsultaGatewayAdapter adapter;

    @BeforeEach
    void setUp() {
        getEjercicio = mock(GetEjercicioByIdUseCase.class);
        searchMovimientos = mock(SearchProveedorMovimientosOrdenPagoUseCase.class);
        getMovimiento = mock(GetProveedorMovimientoOrdenPagoByIdUseCase.class);
        updateMovimiento = mock(UpdateProveedorMovimientoOrdenPagoDatosUseCase.class);
        getProveedorValores = mock(GetProveedorValoresByProveedorMovimientoIdsUseCase.class);
        searchValores = mock(SearchValorMovimientoIdsUseCase.class);
        getNombresProveedores = mock(GetNombresByProveedorIdsUseCase.class);
        adapter = new OrdenPagoConsultaGatewayAdapter(
                getEjercicio, searchMovimientos, getMovimiento, updateMovimiento,
                getProveedorValores, searchValores, getNombresProveedores);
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

    private static SearchProveedorMovimientosOrdenPagoUseCase.Request ejercicioCompleto() {
        return new SearchProveedorMovimientosOrdenPagoUseCase.Request(
                OffsetDateTime.parse("2025-01-01T00:00:00Z"),
                OffsetDateTime.parse("2025-12-31T00:00:00Z"),
                null, null, null, null);
    }

    private void valores(List<Long> pedidos, Long numero, String titular, List<Long> encontrados) {
        when(searchValores.searchIds(argThat(r -> r != null
                && Set.copyOf(r.valorMovimientoIds()).equals(Set.copyOf(pedidos))
                && Objects.equals(r.numero(), numero)
                && Objects.equals(r.nombreTitular(), titular)))).thenReturn(encontrados);
    }

    @Test
    void searchTraduceFiltrosYMapeaRazonSocial() {
        var fecha = OffsetDateTime.of(2025, 3, 4, 0, 0, 0, 0, ZoneOffset.UTC);
        var anulada = OffsetDateTime.of(2025, 3, 5, 0, 0, 0, 0, ZoneOffset.UTC);
        when(getEjercicio.getEjercicioById(2025)).thenReturn(Optional.of(ejercicio2025()));
        when(searchMovimientos.searchIds(new SearchProveedorMovimientosOrdenPagoUseCase.Request(
                OffsetDateTime.parse("2025-01-01T00:00:00Z"),
                OffsetDateTime.parse("2025-12-31T00:00:00Z"),
                OffsetDateTime.parse("2025-03-01T00:00:00Z"),
                OffsetDateTime.parse("2025-04-01T00:00:00Z"),
                2, 4))).thenReturn(List.of(101L, 102L));
        when(getProveedorValores.getProveedorValores(List.of(101L, 102L))).thenReturn(List.of(
                new ProveedorValorReferencia(102L, 1002L),
                new ProveedorValorReferencia(101L, 1001L)));
        valores(List.of(1001L, 1002L), null, null, List.of(1001L, 1002L));
        when(searchMovimientos.search(new SearchProveedorMovimientosOrdenPagoUseCase.Filtro(
                List.of(101L, 102L), null, List.of()))).thenReturn(List.of(
                movimiento(102L, 2025, 11L, 4, "Personal", "Sueldos marzo", fecha.plusDays(6), anulada, 2),
                movimiento(101L, 2025, 10L, 3, "Luz del Sur SA", "Pago de luz", fecha, null, 1)));
        when(getNombresProveedores.getNombresByProveedorIds(List.of(4, 3))).thenReturn(List.of(
                new ProveedorNombre(4, "Personal", null),
                new ProveedorNombre(3, "Luz del Sur SA", null)));

        List<OrdenPagoResumen> resultado = adapter.search(new OrdenPagoFiltro(2025, 4,
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 3, 31), null, "  ", 2));

        assertThat(resultado).hasSize(2);
        assertThat(resultado.getFirst().proveedorMovimientoId()).isEqualTo(102L);
        assertThat(resultado.getFirst().proveedor()).isEqualTo("Personal");
        assertThat(resultado.getFirst().anulada()).isTrue();
        assertThat(resultado.getLast().proveedor()).isEqualTo("Luz del Sur SA");
        assertThat(resultado.getLast().anulada()).isFalse();
    }

    /** El titular se busca sólo entre los valores que ya cumplen el número pedido. */
    @Test
    void searchExigeValorYRespetaLaSemanticaDeNumeroYTexto() {
        when(getEjercicio.getEjercicioById(2025)).thenReturn(Optional.of(ejercicio2025()));
        when(searchMovimientos.searchIds(ejercicioCompleto())).thenReturn(List.of(1L, 2L, 3L, 4L, 5L));
        when(getProveedorValores.getProveedorValores(List.of(1L, 2L, 3L, 4L, 5L))).thenReturn(List.of(
                new ProveedorValorReferencia(1L, 101L),
                new ProveedorValorReferencia(2L, 102L),
                new ProveedorValorReferencia(3L, 102L),
                new ProveedorValorReferencia(3L, 101L),
                new ProveedorValorReferencia(4L, 105L),
                new ProveedorValorReferencia(5L, null)));
        valores(List.of(101L, 102L, 105L), 555L, null, List.of(101L, 102L));
        valores(List.of(101L, 102L), null, "luz", List.of(101L));

        adapter.search(new OrdenPagoFiltro(2025, null, null, null, 555L, " luz ", null));

        verify(searchMovimientos).search(new SearchProveedorMovimientosOrdenPagoUseCase.Filtro(
                List.of(1L, 3L, 2L), "luz", List.of(1L, 3L)));
    }

    @Test
    void searchDevuelveOrdenesSinProveedor() {
        var fecha = OffsetDateTime.of(2025, 3, 4, 0, 0, 0, 0, ZoneOffset.UTC);
        when(getEjercicio.getEjercicioById(2025)).thenReturn(Optional.of(ejercicio2025()));
        when(searchMovimientos.searchIds(ejercicioCompleto())).thenReturn(List.of(1L));
        when(getProveedorValores.getProveedorValores(List.of(1L)))
                .thenReturn(List.of(new ProveedorValorReferencia(1L, 101L)));
        valores(List.of(101L), null, null, List.of(101L));
        when(searchMovimientos.search(new SearchProveedorMovimientosOrdenPagoUseCase.Filtro(
                List.of(1L), null, List.of()))).thenReturn(List.of(
                movimiento(1L, 2025, 10L, null, "Personal", "Pago directo", fecha, null, 1)));

        List<OrdenPagoResumen> resultado = adapter.search(
                new OrdenPagoFiltro(2025, null, null, null, null, null, null));

        assertThat(resultado).singleElement().extracting(OrdenPagoResumen::proveedor).isNull();
    }

    @Test
    void searchConTextoFueraDeLatin1DevuelveVacioSinConsultar() {
        when(getEjercicio.getEjercicioById(2025)).thenReturn(Optional.of(ejercicio2025()));

        assertThat(adapter.search(new OrdenPagoFiltro(2025, null, null, null, null, "luz \uD83D\uDE00", null))).isEmpty();
        verifyNoInteractions(searchMovimientos, searchValores);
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
