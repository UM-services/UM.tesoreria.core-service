package um.tesoreria.core.hexagonal.chequera.alcance.domain.model;

/**
 * Alcance de un trabajo masivo de chequeras: lectivo, unidad académica y sede. Es la unidad de
 * exclusión: dos trabajos con el mismo alcance no pueden correr a la vez, dos alcances distintos sí.
 */
public record AlcanceChequera(Integer lectivoId, Integer facultadId, Integer geograficaId) {

    public boolean completo() {
        return lectivoId != null && facultadId != null && geograficaId != null;
    }
}
