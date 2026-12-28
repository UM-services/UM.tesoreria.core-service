package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.Proveedor;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.ProveedorCuenta;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedorByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientoByIdUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetComprobanteByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoEntity;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.mapper.CuentaMovimientoMapper;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository.JpaCuentaMovimientoRepository;
import um.tesoreria.core.hexagonal.track.domain.model.Track;
import um.tesoreria.core.hexagonal.track.domain.ports.in.GetTrackByIdUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JpaCuentaMovimientoRepositoryAdapterTest {

    @Mock JpaCuentaMovimientoRepository jpaCuentaMovimientoRepository;
    @Mock GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;
    @Mock GetProveedorByIdUseCase getProveedorByIdUseCase;
    @Mock GetComprobanteByIdUseCase getComprobanteByIdUseCase;
    @Mock ObjectProvider<GetProveedorMovimientoByIdUseCase> getProveedorMovimientoByIdUseCaseProvider;
    @Mock GetProveedorMovimientoByIdUseCase getProveedorMovimientoByIdUseCase;
    @Mock GetTrackByIdUseCase getTrackByIdUseCase;

    private JpaCuentaMovimientoRepositoryAdapter adapter() {
        return new JpaCuentaMovimientoRepositoryAdapter(jpaCuentaMovimientoRepository, new CuentaMovimientoMapper(),
                getCuentaByNumeroCuentaUseCase, getProveedorByIdUseCase, getComprobanteByIdUseCase,
                getProveedorMovimientoByIdUseCaseProvider, getTrackByIdUseCase);
    }

    @Test
    void enriqueceLasReferenciasEnLosMetodosDeLectura() {
        var fecha = OffsetDateTime.of(2026, 12, 10, 0, 0, 0, 0, ZoneOffset.UTC);
        when(jpaCuentaMovimientoRepository.findByCuentaMovimientoId(1L)).thenReturn(Optional.of(
                CuentaMovimientoEntity.builder().cuentaMovimientoId(1L).fechaContable(fecha)
                        .ordenContable(93).item(2).numeroCuenta(new BigDecimal("40104030026"))
                        .debita((byte) 1).comprobanteId(4).concepto("Asignación").importe(new BigDecimal("100.00"))
                        .proveedorId(714).proveedorMovimientoId(105252L).trackId(41441L).build()));
        when(getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(new BigDecimal("40104030026")))
                .thenReturn(Optional.of(Cuenta.builder().numeroCuenta(new BigDecimal("40104030026"))
                        .nombre("Movilidad").integradora((byte) 0).grado(5).visible((byte) 1)
                        .cuentaContableId(2401L).build()));
        when(getProveedorByIdUseCase.getProveedorById(714)).thenReturn(Optional.of(Proveedor.builder()
                .proveedorId(714).cuit("23-06623884-9").razonSocial("Proveedor")
                .habilitado((byte) 1).cuenta(ProveedorCuenta.builder().numeroCuenta(new BigDecimal("20101090099"))
                        .nombre("Obligaciones").visible((byte) 1).build()).build()));
        when(getComprobanteByIdUseCase.getComprobanteById(4)).thenReturn(Optional.of(Comprobante.builder()
                .comprobanteId(4).descripcion("Factura B").tipoTransaccionId(3).build()));
        when(getProveedorMovimientoByIdUseCaseProvider.getObject()).thenReturn(getProveedorMovimientoByIdUseCase);
        when(getProveedorMovimientoByIdUseCase.getProveedorMovimientoById(105252L)).thenReturn(Optional.of(
                ProveedorMovimiento.builder().proveedorMovimientoId(105252L).proveedorId(714)
                        .comprobanteId(4).prefijo(5).numeroComprobante(40837L).importe(new BigDecimal("100.00"))
                        .created(java.time.LocalDateTime.of(2026, 1, 1, 0, 0)).build()));
        when(getTrackByIdUseCase.getTrackById(41441L)).thenReturn(Optional.of(
                Track.builder().trackId(41441L).descripcion("Asignación Costo").build()));

        var domain = adapter().findByCuentaMovimientoId(1L).orElseThrow();

        assertThat(domain.getCuenta().getNombre()).isEqualTo("Movilidad");
        assertThat(domain.getCuenta().getCreated()).isNull();
        assertThat(domain.getProveedor().getRazonSocial()).isEqualTo("Proveedor");
        assertThat(domain.getProveedor().getCuenta().getNombre()).isEqualTo("Obligaciones");
        assertThat(domain.getComprobante().getDescripcion()).isEqualTo("Factura B");
        assertThat(domain.getProveedorMovimiento().getNumeroComprobante()).isEqualTo(40837L);
        assertThat(domain.getProveedorMovimiento().getComprobante()).isNull();
        assertThat(domain.getProveedorMovimiento().getCreated()).isNull();
        assertThat(domain.getTrack().getDescripcion()).isEqualTo("Asignación Costo");
    }
}
