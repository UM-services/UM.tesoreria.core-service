package um.tesoreria.core.hexagonal.chequera.emision.domain.model;

import java.util.List;

/**
 * Resultado read-only de previsualizar la P.A. del borrador.
 *
 * @param requiereSeleccionReferencia true si no hay referencia y el usuario debe elegir un tipo
 * @param puedeElegirReferencia       true si el usuario tiene el permiso para elegir el tipo
 * @param referencia                  referencia actual (puede ser SIN_REFERENCIA)
 * @param tiposReferencia             tipos candidatos de la misma facultad/sede
 */
public record PoliticaPreview(
        boolean requiereSeleccionReferencia,
        boolean puedeElegirReferencia,
        ReferenciaCuota referencia,
        List<TipoReferenciaCandidato> tiposReferencia) {
}
