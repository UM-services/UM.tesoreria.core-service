package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model;

public record MateriaGuaraniCursada(
        String actividadCodigo,
        String nombre,
        Integer curso,
        String periodo,
        Integer periodoLectivo) {
}
