package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

/** Resumen de borradores ABIERTO por facultad y sede para un lectivo. */
public record ResumenBorradoresSede(
        Integer facultadId,
        String facultadNombre,
        Integer geograficaId,
        String geograficaNombre,
        Long cantidad) {
}
