package um.tesoreria.core.util;

/**
 * Normalización y generación de CUIT para los archivos bancarios de contratados.
 *
 * <p>
 * El legacy (`tesoreria.vb6`, {@code modCUIT.bas}) generaba el CUIT con guiones
 * ({@code XX-DNI-V}) y lo guardaba en la persona; los archivos al banco exigen 11 dígitos.
 * En la migración se decidió <b>no escribir</b> el dato de la persona: el CUIT efectivo
 * se resuelve al generar cada archivo.
 * </p>
 */
public final class CuitTool {

    private static final int[] PESOS = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};

    private CuitTool() {
    }

    /** Quita guiones, puntos, espacios y cualquier carácter no numérico. */
    public static String normalizar(String cuit) {
        if (cuit == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(cuit.length());
        for (char caracter : cuit.toCharArray()) {
            if (Character.isDigit(caracter)) {
                builder.append(caracter);
            }
        }
        return builder.toString();
    }

    public static boolean valido(String cuit) {
        String numero = normalizar(cuit);
        if (numero.length() != 11) {
            return false;
        }
        int verificador = Character.getNumericValue(numero.charAt(10));
        return verificador == digitoVerificador(numero.substring(0, 2), numero.substring(2, 10));
    }

    /**
     * CUIT de 11 dígitos para un archivo: usa el existente si ya es válido y, si no,
     * lo genera con el documento y el sexo (misma regla que {@code generaCUIT}).
     */
    public static String paraArchivo(String cuitExistente, String documento, String sexo) {
        String normalizado = normalizar(cuitExistente);
        if (normalizado.length() == 11) {
            return normalizado;
        }
        return generar(documento, sexo);
    }

    /**
     * Genera el CUIT de 11 dígitos a partir del documento y el sexo ({@code M}/{@code F};
     * cualquier otro valor usa el prefijo 30, como el legacy).
     */
    public static String generar(String documento, String sexo) {
        String dni = normalizar(documento);
        dni = "00000000".concat(dni);
        dni = dni.substring(dni.length() - 8);

        String prefijo = prefijo(sexo);
        int verificador = digitoVerificador(prefijo, dni);
        String sexoNormalizado = sexo == null ? "" : sexo.trim().toUpperCase();
        if (verificador == 10) {
            // El legacy reintenta con el prefijo 23 y verificador 9/4 según el sexo.
            prefijo = "23";
            verificador = "M".equals(sexoNormalizado) ? 9 : "F".equals(sexoNormalizado) ? 4 : 9;
        }
        return prefijo + dni + verificador;
    }

    private static String prefijo(String sexo) {
        String normalizado = sexo == null ? "" : sexo.trim().toUpperCase();
        return switch (normalizado) {
            case "M" -> "20";
            case "F" -> "27";
            default -> "30";
        };
    }

    private static int digitoVerificador(String prefijo, String dni) {
        int suma = 0;
        for (int i = 0; i < 2; i++) {
            suma += PESOS[i] * Character.getNumericValue(prefijo.charAt(i));
        }
        for (int i = 0; i < 8; i++) {
            suma += PESOS[i + 2] * Character.getNumericValue(dni.charAt(i));
        }
        int resto = suma % 11;
        if (resto == 0) {
            return 0;
        }
        if (resto == 1) {
            return 10;
        }
        return 11 - resto;
    }
}
