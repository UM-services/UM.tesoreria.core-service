package um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.Articulo;
import um.tesoreria.core.hexagonal.compras.articulo.domain.model.ArticuloCuenta;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetAllArticulosUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.model.Ubicacion;
import um.tesoreria.core.hexagonal.dependencias.ubicacion.domain.ports.in.GetAllUbicacionesUseCase;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloArticulo;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloCuenta;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloDetalle;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.model.UbicacionArticuloUbicacion;
import um.tesoreria.core.hexagonal.ubicacionArticulo.domain.ports.in.GetAllUbicacionArticulosUseCase;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CostoParameterGatewayAdapterTest {

    @Mock
    GetAllArticulosUseCase getAllArticulosUseCase;
    @Mock
    GetAllComprobantesUseCase getAllComprobantesUseCase;
    @Mock
    GetAllUbicacionesUseCase getAllUbicacionesUseCase;
    @Mock
    GetAllUbicacionArticulosUseCase getAllUbicacionArticulosUseCase;

    @Test
    void mapeaCatalogosYRelacionesAnidadasAlModeloDelSlice() {
        ArticuloCuenta cuenta = ArticuloCuenta.builder().numeroCuenta(new BigDecimal("20101090099"))
                .nombre("Proveedores").build();
        Articulo articulo = Articulo.builder().articuloId(1L).nombre("Papel").numeroCuenta(
                cuenta.getNumeroCuenta()).cuenta(cuenta).build();
        Comprobante comprobante = Comprobante.builder().comprobanteId(2).descripcion("Factura A")
                .debita((byte) 1).build();
        Ubicacion ubicacion = Ubicacion.builder().ubicacionId(3).nombre("Depósito").build();
        var ubicacionDetalle = UbicacionArticuloUbicacion.builder().ubicacionId(3).nombre("Depósito").build();
        var cuentaDetalle = UbicacionArticuloCuenta.builder()
                .numeroCuenta(cuenta.getNumeroCuenta()).nombre("Proveedores").build();
        var articuloDetalle = UbicacionArticuloArticulo.builder().articuloId(1L).nombre("Papel")
                .numeroCuenta(cuenta.getNumeroCuenta()).cuenta(cuentaDetalle).build();
        UbicacionArticuloDetalle ubicacionArticulo = UbicacionArticuloDetalle.builder().ubicacionArticuloId(4L)
                .ubicacionId(3).articuloId(1L).numeroCuenta(cuenta.getNumeroCuenta())
                .ubicacion(ubicacionDetalle).articulo(articuloDetalle).cuenta(cuentaDetalle).build();
        when(getAllArticulosUseCase.getAllArticulos()).thenReturn(List.of(articulo));
        when(getAllComprobantesUseCase.getAllComprobantes()).thenReturn(List.of(comprobante));
        when(getAllUbicacionesUseCase.getAllUbicaciones()).thenReturn(List.of(ubicacion));
        when(getAllUbicacionArticulosUseCase.getAll()).thenReturn(List.of(ubicacionArticulo));

        var result = new CostoParameterGatewayAdapter(getAllArticulosUseCase, getAllComprobantesUseCase,
                getAllUbicacionesUseCase, getAllUbicacionArticulosUseCase).findParameters();

        assertThat(result.articulos()).hasSize(1);
        assertThat(result.articulos().getFirst().cuenta().nombre()).isEqualTo("Proveedores");
        assertThat(result.comprobantes().getFirst().descripcion()).isEqualTo("Factura A");
        assertThat(result.ubicacions().getFirst().nombre()).isEqualTo("Depósito");
        assertThat(result.ubicacionArticulos().getFirst().articulo().nombre()).isEqualTo("Papel");
        assertThat(result.ubicacionArticulos().getFirst().ubicacion().ubicacionId()).isEqualTo(3);
    }
}
