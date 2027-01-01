package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model;

public record PreuniversitarioChequera(
        Boolean justCreated,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer alternativaId) {
}
