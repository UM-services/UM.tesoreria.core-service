package um.tesoreria.core.hexagonal.contable.contabilidad.domain.service;

import java.math.BigDecimal;
import java.util.List;

public final class ContabilidadCalculos {

    private ContabilidadCalculos() {
    }

    public static Boolean isSaldoDeudor(BigDecimal cuenta) {
        List<Integer> digitos = List.of(1, 4);
        return digitos.contains(cuenta.divide(new BigDecimal("10000000000.0")).intValue());
    }

    public static Boolean isSaldoAcreedor(BigDecimal cuenta) {
        return !isSaldoDeudor(cuenta);
    }

    /** Clave para cruzar cuentas de distintas consultas sin depender de la escala del número. */
    public static BigDecimal claveCuenta(BigDecimal numeroCuenta) {
        return numeroCuenta.stripTrailingZeros();
    }

}
