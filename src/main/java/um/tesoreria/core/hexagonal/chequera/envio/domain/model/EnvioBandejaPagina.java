package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

import java.util.List;

/** Página de la bandeja de control de envíos (paginación del servidor). */
public record EnvioBandejaPagina(
        List<EnvioBandejaItem> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static EnvioBandejaPagina vacia(int page, int size) {
        return new EnvioBandejaPagina(List.of(), page, size, 0, 0);
    }
}
