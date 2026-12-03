package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service;

import org.springframework.dao.DuplicateKeyException;

import java.sql.SQLException;

/**
 * Distingue una clave duplicada real del resto de los errores de integridad. Un duplicado en
 * {@code chequera_pago_asiento} no es una carrera recuperable: reintentarlo vuelve a chocar y
 * sólo demora la respuesta; hay que informarlo como error de negocio.
 */
public final class ClavesDuplicadas {

    private static final int MYSQL_CLAVE_DUPLICADA = 1062;

    private ClavesDuplicadas() {
    }

    public static boolean es(Throwable error) {
        for (Throwable actual = error; actual != null; actual = actual.getCause()) {
            if (actual instanceof DuplicateKeyException) {
                return true;
            }
            if (actual instanceof SQLException sql && sql.getErrorCode() == MYSQL_CLAVE_DUPLICADA) {
                return true;
            }
            String mensaje = actual.getMessage();
            if (mensaje != null && mensaje.contains("Duplicate entry")) {
                return true;
            }
        }
        return false;
    }

    /** Duplicado de la clave única {@code CPA_Fac_ID} de {@code chequera_pago_asiento}. */
    public static boolean enChequeraPagoAsiento(Throwable error) {
        for (Throwable actual = error; actual != null; actual = actual.getCause()) {
            String mensaje = actual.getMessage();
            if (mensaje != null
                    && (mensaje.contains("CPA_Fac_ID") || mensaje.contains("chequera_pago_asiento"))) {
                return true;
            }
        }
        return false;
    }

}
