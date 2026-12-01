package um.tesoreria.core.hexagonal.consultas.application.service;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public final class ConsultaReporteUtil {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private ConsultaReporteUtil() {
    }

    public static String fecha(OffsetDateTime value) {
        return value == null ? "" : FECHA.format(value);
    }

    public static String siNo(Byte value) {
        return value != null && value == 1 ? "Sí" : "No";
    }

    public static String texto(String value) {
        return value == null ? "" : value;
    }

    public static String entero(Integer value) {
        return value == null ? "" : value.toString();
    }

}
