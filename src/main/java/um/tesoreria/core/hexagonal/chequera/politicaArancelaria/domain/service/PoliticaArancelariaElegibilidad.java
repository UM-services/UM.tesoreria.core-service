package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.service;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;

import java.time.LocalDate;

/**
 * Reglas puras de elegibilidad de la P.A. automática.
 *
 * <p>El filtro del pedido es: 3.er vencimiento ya pasado, no pagada, no de baja y no compensada.
 * Las guardas técnicas adicionales (fechas/importes base ordenados) se validan antes de tocar el
 * código de barras para no mover fechas en silencio.</p>
 */
public final class PoliticaArancelariaElegibilidad {

    private PoliticaArancelariaElegibilidad() {
    }

    /** Cuota que el proceso automático puede tomar. */
    public static boolean esCandidata(PoliticaArancelariaCuota cuota, LocalDate hoy) {
        return cuota != null
                && !activo(cuota.getPagado())
                && !activo(cuota.getBaja())
                && !activo(cuota.getCompensada())
                && cuota.getVencimiento3() != null
                && cuota.getVencimiento3().toLocalDate().isBefore(hoy)
                && cuota.getImporte1() != null
                && cuota.getImporte1().signum() > 0;
    }

    /** Las fechas no las toca la P.A.; si están desordenadas, el código de barras las movería. */
    public static boolean fechasOrdenadas(PoliticaArancelariaCuota cuota) {
        if (cuota.getVencimiento1() == null || cuota.getVencimiento2() == null
                || cuota.getVencimiento3() == null) {
            return false;
        }
        if (cuota.getVencimiento2().isBefore(cuota.getVencimiento1())) {
            return false;
        }
        return !cuota.getVencimiento3().isBefore(cuota.getVencimiento2());
    }

    /** Base 1/2: la P.A. no la modifica; si está desordenada no se puede calcular el código. */
    public static boolean importesBaseOrdenados(PoliticaArancelariaCuota cuota) {
        if (cuota.getImporte1() == null || cuota.getImporte2() == null) {
            return false;
        }
        return cuota.getImporte1().signum() > 0
                && cuota.getImporte2().compareTo(cuota.getImporte1()) >= 0;
    }

    private static boolean activo(Byte flag) {
        return flag != null && flag != 0;
    }
}
