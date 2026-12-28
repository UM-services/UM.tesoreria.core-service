package um.tesoreria.core.hexagonal.compras.proveedor.domain.model;

import java.util.List;

public record ProveedorPagina(
        List<Proveedor> data,
        long totalElements,
        int totalPages,
        int currentPage,
        int pageSize) {
}
