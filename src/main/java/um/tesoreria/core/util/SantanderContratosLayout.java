package um.tesoreria.core.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Layout de archivo de sueldos Santander para <b>contratados</b> (producto 13).
 *
 * <p>
 * Contrato heredado del legacy {@code tesoreria.vb6} ({@code clsHeaderSueldosSantander},
 * {@code clsDetalleSueldosSantander}, {@code clsTrailerSueldosSantander}): cada línea tiene
 * exactamente 650 caracteres, terminador CRLF y encoding ANSI (windows-1252). Es el mismo
 * layout que ya usa {@code haberes-core} para liquidaciones, con el código de producto de
 * contratados ({@code 013}), acuerdo Santander ({@code 01}) y forma de pago {@code 50}.
 * </p>
 */
public final class SantanderContratosLayout {

    public static final String CUIT_EMPRESA = "30518594466";

    public static final int LONGITUD_LINEA = 650;

    private static final String PRODUCTO_CONTRATADOS = "013";
    private static final String ACUERDO_SANTANDER = "01";
    private static final String CANAL = "007";
    private static final int FORMA_PAGO = 50;

    public static final String FIN_LINEA = "\r\n";

    public static final Charset CHARSET_ANSI = Charset.forName("windows-1252");

    private static final String ESPACIOS_611 = " ".repeat(611);
    private static final String ESPACIOS_612 = " ".repeat(612);
    private static final String ESPACIOS_162 = " ".repeat(162);
    private static final String ESPACIOS_102 = " ".repeat(102);
    private static final String ESPACIOS_51 = " ".repeat(51);
    private static final String ESPACIOS_11 = " ".repeat(11);
    private static final String ESPACIOS_7 = " ".repeat(7);
    private static final String ESPACIOS_4 = "    ";
    private static final String ESPACIOS_3 = "   ";
    private static final String CEROS_83 = "0".repeat(83);
    private static final String CEROS_25 = "0".repeat(25);
    private static final String CEROS_17 = "0".repeat(17);
    private static final String CEROS_11 = "0".repeat(11);
    private static final String CEROS_8 = "0".repeat(8);

    private SantanderContratosLayout() {
    }

    public static String header(int numEnvio) {
        return "H"
                + CUIT_EMPRESA
                + "0"
                + PRODUCTO_CONTRATADOS
                + ACUERDO_SANTANDER
                + CANAL
                + numero(numEnvio, 5)
                + "00000"
                + ESPACIOS_7
                + " "
                + ESPACIOS_611;
    }

    /**
     * Registro de detalle de un beneficiario.
     *
     * @param numBeneficiario personaId o el documento del delegado
     * @param cuil           CUIT de 11 dígitos
     * @param cbu            CBU de 22 dígitos
     */
    public static String detalle(long numBeneficiario, Integer anho, Integer mes, String apellidoNombre, String cuil,
            String cbu, LocalDate fechaPago, BigDecimal importe) {
        return "D"
                + " "
                + "0"
                + numero(numBeneficiario, 15)
                + "RC"
                + numero((long) anho * 100L + mes, 15)
                + "0000"
                + texto(apellidoNombre, 30)
                + ESPACIOS_51
                + "00000"
                + ESPACIOS_4
                + CEROS_83
                + ESPACIOS_11
                + cuil
                + ESPACIOS_162
                + "N"
                + numero(54, 4)
                + cbuConFormato(cbu)
                + CEROS_8
                + fechaPago.format(DateTimeFormatter.BASIC_ISO_DATE)
                + numero(centavos(importe), 15)
                + numero(FORMA_PAGO, 2)
                + ESPACIOS_3
                + CEROS_11
                + ESPACIOS_3
                + CEROS_11
                + ESPACIOS_3
                + CEROS_11
                + ESPACIOS_3
                + CEROS_25
                + " "
                + CEROS_17
                + ESPACIOS_102;
    }

    public static String trailer(BigDecimal total, int cantidad) {
        return "T"
                + numero(0L, 15)
                + numero(centavos(total), 15)
                + numero(cantidad, 7)
                + ESPACIOS_612;
    }

    /** Serializa con CRLF y encoding ANSI, incluyendo el CRLF final (como el legacy). */
    public static byte[] serializar(List<String> lineas) {
        StringBuilder builder = new StringBuilder();
        for (String linea : lineas) {
            if (linea.length() != LONGITUD_LINEA) {
                throw new IllegalStateException(
                        "Línea de longitud inválida: " + linea.length() + " (esperado " + LONGITUD_LINEA + ")");
            }
            builder.append(linea).append(FIN_LINEA);
        }
        return builder.toString().getBytes(CHARSET_ANSI);
    }

    static String cbuConFormato(String cbu) {
        if (cbu == null || cbu.length() != 22) {
            throw new IllegalArgumentException("CBU inválido: " + cbu);
        }
        return "0" + cbu.substring(0, 8) + "000" + cbu.substring(8);
    }

    static long centavos(BigDecimal importe) {
        BigDecimal valor = importe == null ? BigDecimal.ZERO : importe;
        return valor.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    private static String numero(long valor, int largo) {
        String texto = Long.toString(valor);
        if (texto.length() > largo) {
            throw new IllegalArgumentException("Valor " + valor + " no entra en " + largo + " posiciones");
        }
        return "0".repeat(largo - texto.length()) + texto;
    }

    private static String texto(String valor, int largo) {
        String normalizado = valor == null ? "" : valor;
        if (normalizado.length() >= largo) {
            return normalizado.substring(0, largo);
        }
        return normalizado + " ".repeat(largo - normalizado.length());
    }
}
