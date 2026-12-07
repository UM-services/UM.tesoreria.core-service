package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model;

import java.time.LocalDate;

/**
 * Contexto de una corrida de P.A.
 *
 * @param hoy            fecha de negocio (zona Buenos Aires)
 * @param lectivoId      lectivo corriente, usado para resolver el diseño de referencia
 * @param dryRun         calcula y reporta sin persistir
 * @param plazoDias      días de la prórroga (10)
 * @param usarReferencia usar la cuota/diseño de referencia
 * @param marcarManual   marcar {@code manual = 1} al aplicar
 * @param jobId          corrida masiva; {@code null} en el endpoint manual
 * @param tareaId        tarea del job; {@code null} en el endpoint manual
 */
public record PoliticaArancelariaContexto(
        LocalDate hoy,
        Integer lectivoId,
        boolean dryRun,
        int plazoDias,
        boolean usarReferencia,
        boolean marcarManual,
        Long jobId,
        Long tareaId) {

    public static PoliticaArancelariaContexto manual(LocalDate hoy, Integer lectivoId, boolean dryRun) {
        return new PoliticaArancelariaContexto(hoy, lectivoId, dryRun, 10, true, true, null, null);
    }
}
