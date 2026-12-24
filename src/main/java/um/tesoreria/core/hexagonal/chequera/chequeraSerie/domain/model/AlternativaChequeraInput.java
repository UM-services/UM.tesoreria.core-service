package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model;

public record AlternativaChequeraInput(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                       Integer productoId, Integer alternativaId, String titulo, int cuotas) {
}
