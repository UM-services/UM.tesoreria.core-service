package um.tesoreria.core.hexagonal.chequera.materiasInscriptas.domain.model;

import java.util.List;

public record InscripcionMateriasSium(
        Integer curso,
        String plan,
        String carrera,
        String observaciones,
        List<MateriaCursadaSium> materias) {
}
