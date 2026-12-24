package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.util.List;

/** Página del listado liviano de borradores abiertos. */
public record BorradorListadoPagina(List<BorradorListadoItem> items, long total, int page, int size) {
}
