package um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.articulo.domain.ports.in.GetArticuloByIdUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.dto.ArticuloProveedorResponse;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.dto.CuentaProveedorResponse;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.infrastructure.web.dto.ProveedorArticuloResponse;

@Component
@RequiredArgsConstructor
public class ProveedorArticuloDtoMapper {

    private final GetArticuloByIdUseCase getArticuloByIdUseCase;

    public ProveedorArticuloResponse toResponse(ProveedorArticulo domain) {
        if (domain == null) return null;
        return ProveedorArticuloResponse.builder()
                .proveedorArticuloId(domain.proveedorArticuloId())
                .proveedorMovimientoId(domain.proveedorMovimientoId())
                .orden(domain.orden())
                .articuloId(domain.articuloId())
                .cantidad(domain.cantidad())
                .concepto(domain.concepto())
                .precioUnitario(domain.precioUnitario())
                .precioFinal(domain.precioFinal())
                .entregado(domain.entregado())
                .asignado(domain.asignado())
                .articulo(toArticulo(domain.articuloId()))
                .build();
    }

    private ArticuloProveedorResponse toArticulo(Long articuloId) {
        if (articuloId == null) return null;
        var optional = getArticuloByIdUseCase.getArticuloById(articuloId);
        if (optional.isEmpty()) return null;
        var articulo = optional.get();
        var cuenta = articulo.getCuenta();
        return ArticuloProveedorResponse.builder()
                .articuloId(articulo.getArticuloId())
                .nombre(articulo.getNombre())
                .descripcion(articulo.getDescripcion())
                .unidad(articulo.getUnidad())
                .precio(articulo.getPrecio())
                .inventariable(articulo.getInventariable())
                .stockMinimo(articulo.getStockMinimo())
                .numeroCuenta(articulo.getNumeroCuenta())
                .tipo(articulo.getTipo())
                .directo(articulo.getDirecto())
                .habilitado(articulo.getHabilitado())
                .cuenta(cuenta == null ? null : CuentaProveedorResponse.builder()
                        .numeroCuenta(cuenta.getNumeroCuenta())
                        .nombre(cuenta.getNombre())
                        .integradora(cuenta.getIntegradora())
                        .grado(cuenta.getGrado())
                        .grado1(cuenta.getGrado1())
                        .grado2(cuenta.getGrado2())
                        .grado3(cuenta.getGrado3())
                        .grado4(cuenta.getGrado4())
                        .geograficaId(cuenta.getGeograficaId())
                        .fechaBloqueo(cuenta.getFechaBloqueo())
                        .visible(cuenta.getVisible())
                        .cuentaContableId(cuenta.getCuentaContableId())
                        .build())
                .build();
    }
}
