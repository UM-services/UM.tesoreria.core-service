package um.tesoreria.core.hexagonal.ubicacionArticulo.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.Articulo;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.Cuenta;
import um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in.GetCuentaByNumeroCuentaUseCase;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.model.Ubicacion;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.ports.in.GetUbicacionByIdUseCase;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloDetalle;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UbicacionArticuloReferenciasGatewayAdapterTest {

    @Mock
    private GetUbicacionByIdUseCase getUbicacionByIdUseCase;
    @Mock
    private GetArticuloByIdUseCase getArticuloByIdUseCase;
    @Mock
    private GetCuentaByNumeroCuentaUseCase getCuentaByNumeroCuentaUseCase;

    @Test
    void completaUnaAsignacionConLosMismosCamposQueLasAsociaciones() {
        var adapter = new UbicacionArticuloReferenciasGatewayAdapter(getUbicacionByIdUseCase, getArticuloByIdUseCase,
                getCuentaByNumeroCuentaUseCase);
        var cuenta = Cuenta.builder().numeroCuenta(new BigDecimal("10401010001")).nombre("Cuenta")
                .integradora((byte) 0).grado(5).grado1(new BigDecimal("10000000000"))
                .geograficaId(1).fechaBloqueo(OffsetDateTime.parse("2026-01-02T03:04:05Z")).visible((byte) 1)
                .cuentaContableId(9L).created(LocalDateTime.of(2020, 1, 2, 3, 4, 5))
                .updated(LocalDateTime.of(2026, 1, 2, 3, 4, 5)).build();
        var ubicacion = Ubicacion.builder().ubicacionId(3).nombre("Depósito").dependenciaId(10).geograficaId(1).build();
        var articulo = Articulo.builder().articuloId(1L).nombre("Papel").descripcion("A4").unidad("resma")
                .precio(new BigDecimal("100.50")).inventariable((byte) 1).stockMinimo(5L)
                .numeroCuenta(cuenta.getNumeroCuenta()).tipo("gasto").directo((byte) 0).habilitado((byte) 1)
                .cuenta(ArticuloCuenta.builder().numeroCuenta(cuenta.getNumeroCuenta()).nombre(cuenta.getNombre())
                        .integradora(cuenta.getIntegradora()).grado(cuenta.getGrado()).grado1(cuenta.getGrado1())
                        .grado2(cuenta.getGrado2()).grado3(cuenta.getGrado3()).grado4(cuenta.getGrado4())
                        .geograficaId(cuenta.getGeograficaId()).fechaBloqueo(cuenta.getFechaBloqueo())
                        .visible(cuenta.getVisible()).cuentaContableId(cuenta.getCuentaContableId())
                        .created(cuenta.getCreated()).updated(cuenta.getUpdated()).build()).build();
        when(getUbicacionByIdUseCase.getUbicacionById(3)).thenReturn(Optional.of(ubicacion));
        when(getArticuloByIdUseCase.getArticuloById(1L)).thenReturn(Optional.of(articulo));
        when(getCuentaByNumeroCuentaUseCase.getCuentaByNumeroCuenta(cuenta.getNumeroCuenta()))
                .thenReturn(Optional.of(cuenta));
        var asignacion = UbicacionArticulo.builder().ubicacionArticuloId(4L).ubicacionId(3).articuloId(1L)
                .numeroCuenta(cuenta.getNumeroCuenta()).build();

        UbicacionArticuloDetalle detalle = adapter.completar(asignacion);

        assertThat(detalle.getUbicacionArticuloId()).isEqualTo(4L);
        assertThat(detalle.getUbicacion().getNombre()).isEqualTo("Depósito");
        assertThat(detalle.getUbicacion().getDependenciaId()).isEqualTo(10);
        assertThat(detalle.getArticulo().getNombre()).isEqualTo("Papel");
        assertThat(detalle.getArticulo().getCuenta().getNumeroCuenta()).isEqualByComparingTo("10401010001");
        assertThat(detalle.getCuenta().getVisible()).isEqualTo((byte) 1);
        assertThat(detalle.getCuenta().getUpdated()).isEqualTo(LocalDateTime.of(2026, 1, 2, 3, 4, 5));
        verify(getUbicacionByIdUseCase).getUbicacionById(3);
    }

    @Test
    void completaEnLoteReutilizaLasReferenciasPorId() {
        var adapter = new UbicacionArticuloReferenciasGatewayAdapter(getUbicacionByIdUseCase, getArticuloByIdUseCase,
                getCuentaByNumeroCuentaUseCase);
        var ubicacion = Ubicacion.builder().ubicacionId(3).nombre("Depósito").build();
        var articulo = Articulo.builder().articuloId(1L).nombre("Papel").build();
        when(getUbicacionByIdUseCase.getUbicacionById(3)).thenReturn(Optional.of(ubicacion));
        when(getArticuloByIdUseCase.getArticuloById(1L)).thenReturn(Optional.of(articulo));
        var primera = UbicacionArticulo.builder().ubicacionArticuloId(1L).ubicacionId(3).articuloId(1L).build();
        var segunda = UbicacionArticulo.builder().ubicacionArticuloId(2L).ubicacionId(3).articuloId(1L).build();

        var detalles = adapter.completar(List.of(primera, segunda));

        assertThat(detalles).extracting(UbicacionArticuloDetalle::getUbicacionArticuloId).containsExactly(1L, 2L);
        assertThat(detalles.getFirst().getUbicacion().getNombre()).isEqualTo("Depósito");
        assertThat(detalles.getFirst().getCuenta()).isNull();
        verify(getUbicacionByIdUseCase).getUbicacionById(3);
        verify(getArticuloByIdUseCase).getArticuloById(1L);
    }
}
