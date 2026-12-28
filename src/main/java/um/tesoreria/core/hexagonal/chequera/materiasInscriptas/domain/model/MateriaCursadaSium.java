package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model;

public record MateriaCursadaSium(
        Integer facultadId,
        Integer planId,
        String materiaId,
        String nombre,
        Integer curso,
        Integer periodo) {
}
