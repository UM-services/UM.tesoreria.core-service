package um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model;

public record CalcularArancelCommand(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
}
