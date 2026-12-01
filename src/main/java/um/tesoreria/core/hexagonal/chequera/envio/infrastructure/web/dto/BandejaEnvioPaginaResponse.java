package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto;

import java.util.List;

public record BandejaEnvioPaginaResponse(
        List<BandejaEnvioItemResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
