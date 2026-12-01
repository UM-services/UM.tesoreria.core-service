package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Fila de la bandeja de control de envíos: el estado de una chequera del padrón enriquecido con el
 * ledger de envío ({@code chequera_envio_solicitud}).
 *
 * <p>{@code fechaEnvio}, {@code origen}, {@code intentos} y {@code ultimoError} salen del ledger;
 * los envíos anteriores a su creación aparecen con {@code origen = HISTORICO} y sin fecha.</p>
 */
public record EnvioBandejaItem(
        Long chequeraId,
        Integer facultadId,
        Integer tipoChequeraId,
        Long chequeraSerieId,
        Integer geograficaId,
        BigDecimal personaId,
        Integer documentoId,
        String personaNombre,
        String tipoChequera,
        String emailPersonal,
        String emailInstitucional,
        boolean emailPersonalValido,
        boolean emailInstitucionalValido,
        EnvioBandejaEstado estado,
        String motivo,
        OffsetDateTime fechaEnvio,
        String origen,
        int intentos,
        String ultimoError) {

    /** Número de chequera que muestra la grilla: {@code facultad/tipo/serie}. */
    public String numero() {
        return facultadId + "/" + tipoChequeraId + "/" + chequeraSerieId;
    }
}
