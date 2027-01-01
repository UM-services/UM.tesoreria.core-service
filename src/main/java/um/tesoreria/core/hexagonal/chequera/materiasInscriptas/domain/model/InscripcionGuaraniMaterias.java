package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model;

import java.util.List;

public record InscripcionGuaraniMaterias(
        Integer propuesta,
        Integer planVersion,
        String carrera,
        Integer cursoInscripcion,
        List<MateriaGuaraniCursada> materias) {
}
