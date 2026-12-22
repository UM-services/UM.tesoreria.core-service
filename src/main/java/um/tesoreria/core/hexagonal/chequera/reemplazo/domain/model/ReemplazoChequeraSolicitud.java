package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model;

public record ReemplazoChequeraSolicitud(
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer facultadIdNueva,
        Integer tipoChequeraIdNueva,
        Long chequeraSerieIdNueva) {
}
