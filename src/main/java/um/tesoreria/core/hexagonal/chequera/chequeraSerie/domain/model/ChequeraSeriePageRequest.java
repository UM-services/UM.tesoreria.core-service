package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

public record ChequeraSeriePageRequest(int page, int size, ChequeraSerieOrden orden) {
}
