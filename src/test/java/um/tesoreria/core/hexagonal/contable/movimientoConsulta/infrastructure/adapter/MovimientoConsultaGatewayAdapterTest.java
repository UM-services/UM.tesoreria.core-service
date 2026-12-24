package um.tesoreria.core.hexagonal.contable.movimientoConsulta.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorNombre;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetNombresByProveedorIdsUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentasByNumeroCuentaInUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.LineaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CountByFechaContableUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindLineasByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindLineasByFechaContableUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoConsultaGatewayAdapterTest {

    private static final OffsetDateTime DIA = OffsetDateTime.of(2025, 3, 1, 0, 0, 0, 0, ZoneOffset.UTC);
    private static final OffsetDateTime SIGUIENTE = OffsetDateTime.of(2025, 3, 2, 0, 0, 0, 0, ZoneOffset.UTC);

    @Mock CountByFechaContableUseCase countByFechaContableUseCase;
    @Mock FindLineasByFechaContableUseCase findLineasByFechaContableUseCase;
    @Mock FindLineasByAsientoUseCase findLineasByAsientoUseCase;
    @Mock GetCuentasByNumeroCuentaInUseCase getCuentasByNumeroCuentaInUseCase;
    @Mock GetAllComprobantesUseCase getAllComprobantesUseCase;
    @Mock GetNombresByProveedorIdsUseCase getNombresByProveedorIdsUseCase;
    @InjectMocks MovimientoConsultaGatewayAdapter adapter;

    private LineaMovimiento linea() {
        return new LineaMovimiento(7L, DIA, 4, 1, new BigDecimal("11101010001"), (byte) 1,
                new BigDecimal("100.00"), "concepto", 3, 9, (byte) 0);
    }

    @Test
    void mapeaLineasConteoYCrucesDeNombres() {
        when(countByFechaContableUseCase.countByFechaContable(DIA, SIGUIENTE)).thenReturn(5L);
        when(findLineasByFechaContableUseCase.findLineasByFechaContable(DIA, SIGUIENTE, 11))
                .thenReturn(List.of(linea()));
        when(findLineasByAsientoUseCase.findLineasByAsiento(DIA, SIGUIENTE, 4)).thenReturn(List.of(linea()));
        when(getCuentasByNumeroCuentaInUseCase.findAllByNumeroCuentaIn(List.of(new BigDecimal("11101010001"))))
                .thenReturn(List.of(Cuenta.builder().numeroCuenta(new BigDecimal("11101010001")).nombre("Caja").build()));
        when(getAllComprobantesUseCase.getAllComprobantes()).thenReturn(List.of(
                Comprobante.builder().comprobanteId(3).descripcion("Factura B").build()));
        when(getNombresByProveedorIdsUseCase.getNombresByProveedorIds(Set.of(9))).thenReturn(List.of(
                new ProveedorNombre(9, "Proveedor Nueve", "30-90000009-1")));

        var cantidad = adapter.countByFechaContable(DIA, SIGUIENTE);
        var porFecha = adapter.findLineasByFechaContable(DIA, SIGUIENTE, 11);
        var porAsiento = adapter.findLineasByAsiento(DIA, SIGUIENTE, 4);
        var cuentas = adapter.findCuentas(List.of(new BigDecimal("11101010001")));
        var comprobantes = adapter.findComprobantes();
        var proveedores = adapter.findProveedores(Set.of(9));

        assertThat(cantidad).isEqualTo(5L);
        assertThat(porFecha).singleElement().satisfies(l -> {
            assertThat(l.cuentaMovimientoId()).isEqualTo(7L);
            assertThat(l.comprobanteId()).isEqualTo(3);
            assertThat(l.proveedorId()).isEqualTo(9);
            assertThat(l.importe()).isEqualByComparingTo("100.00");
        });
        assertThat(porAsiento).containsExactlyElementsOf(porFecha);
        assertThat(cuentas).singleElement().satisfies(c -> assertThat(c.nombre()).isEqualTo("Caja"));
        assertThat(comprobantes).singleElement().satisfies(c -> assertThat(c.descripcion()).isEqualTo("Factura B"));
        assertThat(proveedores).singleElement().satisfies(p -> {
            assertThat(p.proveedorId()).isEqualTo(9);
            assertThat(p.razonSocial()).isEqualTo("Proveedor Nueve");
            assertThat(p.cuit()).isEqualTo("30-90000009-1");
        });
        verify(findLineasByFechaContableUseCase).findLineasByFechaContable(DIA, SIGUIENTE, 11);
        verify(findLineasByAsientoUseCase).findLineasByAsiento(DIA, SIGUIENTE, 4);
    }
}
