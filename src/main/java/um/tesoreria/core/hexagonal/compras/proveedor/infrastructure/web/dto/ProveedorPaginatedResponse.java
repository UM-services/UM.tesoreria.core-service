package um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.dto;

import java.util.List;

public record ProveedorPaginatedResponse<T>(
        List<T> data,
        long totalElements,
        int totalPages,
        int currentPage,
        int pageSize) {
}
