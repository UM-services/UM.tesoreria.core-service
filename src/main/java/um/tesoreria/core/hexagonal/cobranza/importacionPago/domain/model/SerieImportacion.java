package um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model;

/**
 * Datos mínimos de una chequera serie que necesita la importación de rendiciones.
 */
public record SerieImportacion(
        Integer alternativaId,
        String facultadNombre,
        String tipoChequeraNombre,
        String geograficaNombre,
        String personaNombre) {
}
