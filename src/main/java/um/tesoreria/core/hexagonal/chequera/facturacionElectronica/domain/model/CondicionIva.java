package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model;

import java.util.List;

/**
 * Condiciones IVA admitidas para la delegación de facturación electrónica.
 * Son los valores históricos del formulario de gestión (texto exacto que consume el facturador).
 */
public final class CondicionIva {

    public static final List<String> VALORES = List.of(
            "Consumidor Final",
            "Exento",
            "Exportación",
            "Monotributista",
            "Responsable Inscripto",
            "Responsable No Inscripto");

    private CondicionIva() {
    }

    public static boolean esValida(String condicionIva) {
        return condicionIva != null && VALORES.contains(condicionIva);
    }
}
