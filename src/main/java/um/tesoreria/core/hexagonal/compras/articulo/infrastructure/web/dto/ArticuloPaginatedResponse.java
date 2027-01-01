package um.tesoreria.core.hexagonal.compras.articulo.infrastructure.web.dto;

import java.util.List;

public record ArticuloPaginatedResponse<T>(
        List<T> data,
        long totalElements,
        int totalPages,
        int currentPage,
        int pageSize) {
}
