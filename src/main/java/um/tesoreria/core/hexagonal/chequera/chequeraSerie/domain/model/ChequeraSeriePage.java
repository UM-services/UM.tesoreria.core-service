package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

import java.util.List;

public record ChequeraSeriePage(List<ChequeraSerie> content, long totalElements, int page, int size,
                                ChequeraSerieOrden orden) {
}
