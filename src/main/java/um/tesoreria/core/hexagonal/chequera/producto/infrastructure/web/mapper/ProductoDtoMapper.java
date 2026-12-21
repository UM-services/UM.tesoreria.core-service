package um.tesoreria.core.hexagonal.chequera.producto.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.ProductoTipoChequera;
import um.tesoreria.core.hexagonal.chequera.producto.domain.model.Producto;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.web.dto.ProductoRequest;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.web.dto.ProductoResponse;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.web.dto.ProductoTipoChequeraResponse;

@Component
public class ProductoDtoMapper {

    public Producto toDomain(ProductoRequest request) {
        if (request == null) return null;
        return Producto.builder()
                .productoId(request.getProductoId())
                .nombre(request.getNombre())
                .build();
    }

    public ProductoResponse toResponse(Producto domain) {
        if (domain == null) return null;
        return ProductoResponse.builder()
                .productoId(domain.getProductoId())
                .nombre(domain.getNombre())
                .build();
    }

    public ProductoTipoChequeraResponse toResponse(ProductoTipoChequera domain) {
        if (domain == null) return null;
        return ProductoTipoChequeraResponse.builder()
                .lectivototalId(domain.getLectivototalId())
                .productoId(domain.getProductoId())
                .nombre(domain.getNombre())
                .facultadId(domain.getFacultadId())
                .lectivoId(domain.getLectivoId())
                .tipochequeraId(domain.getTipochequeraId())
                .created(domain.getCreated())
                .updated(domain.getUpdated())
                .build();
    }
}
