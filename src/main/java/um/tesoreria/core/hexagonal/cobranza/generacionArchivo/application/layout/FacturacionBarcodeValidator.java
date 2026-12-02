package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout;

import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Valida que el código de barras RapiPago/GIRE guardado en la cuota sea consistente con los
 * importes y vencimientos de la deuda que se va a facturar.
 *
 * <p>El layout de PagoMisCuentas y Click de Pagos copia el código de barras persistido. Si quedó
 * viejo (por ejemplo, calculado cuando los importes eran cero) la boleta se emite con un código
 * inválido. Esta validación se usa en la previsualización y bloquea la generación.</p>
 */
public final class FacturacionBarcodeValidator {

    private static final int LONGITUD = 52;
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("ddMMyyyy");

    private FacturacionBarcodeValidator() {
    }

    /**
     * @return lista de descripciones de inconsistencias; vacía si el código es consistente.
     */
    public static List<String> inconsistencias(CuotaDeuda cuota) {
        List<String> errores = new ArrayList<>();
        if (cuota == null) {
            return errores;
        }
        String codigo = cuota.getCodigoBarras() == null ? "" : cuota.getCodigoBarras().trim();
        if (codigo.isEmpty()) {
            errores.add("código de barras vacío");
            return errores;
        }
        if (codigo.length() != LONGITUD) {
            errores.add("código de barras con longitud " + codigo.length() + " (esperado " + LONGITUD + ")");
            return errores;
        }
        if (!codigo.chars().allMatch(Character::isDigit)) {
            errores.add("código de barras con caracteres no numéricos");
            return errores;
        }
        if (!"255".equals(codigo.substring(0, 3))) {
            errores.add("código de barras con código GIRE distinto de 255");
        }

        comparar(errores, "unidad académica", codigo.substring(3, 5), String.format("%02d", nvl(cuota.getFacultadId())));
        comparar(errores, "tipo de chequera", codigo.substring(5, 8), String.format("%03d", nvl(cuota.getTipoChequeraId())));
        comparar(errores, "número de chequera", codigo.substring(8, 13), String.format("%05d", nvl(cuota.getChequeraSerieId())));
        comparar(errores, "producto", codigo.substring(13, 14), String.format("%d", nvl(cuota.getProductoId())));
        comparar(errores, "mes", codigo.substring(14, 16), String.format("%02d", nvl(cuota.getMes())));
        int anho = nvl(cuota.getAnho());
        comparar(errores, "año", codigo.substring(16, 18), String.format("%02d", anho > 2000 ? anho - 2000 : anho));
        comparar(errores, "cuota", codigo.substring(18, 20), String.format("%02d", nvl(cuota.getCuotaId())));

        long importe1 = LayoutFormat.entero(cuota.getImporte1());
        long importe2 = LayoutFormat.entero(cuota.getImporte2());
        long importe3 = LayoutFormat.entero(cuota.getImporte3());
        comparar(errores, "importe del 1er vencimiento", codigo.substring(20, 27), String.format("%07d", importe1));
        comparar(errores, "diferencia del 2do vencimiento", codigo.substring(35, 40), String.format("%05d", importe2 - importe1));
        comparar(errores, "diferencia del 3er vencimiento", codigo.substring(43, 48), String.format("%05d", importe3 - importe2));

        if (cuota.getVencimiento1() != null) {
            OffsetDateTime vencimiento1 = cuota.getVencimiento1().plusHours(3);
            comparar(errores, "fecha del 1er vencimiento", codigo.substring(27, 35), vencimiento1.format(FECHA));
        }
        if (cuota.getVencimiento1() != null && cuota.getVencimiento2() != null) {
            long dias = ChronoUnit.DAYS.between(
                    cuota.getVencimiento1().plusHours(3).toLocalDate(),
                    cuota.getVencimiento2().plusHours(3).toLocalDate());
            comparar(errores, "días al 2do vencimiento", codigo.substring(40, 43), String.format("%03d", dias));
        }
        if (cuota.getVencimiento2() != null && cuota.getVencimiento3() != null) {
            long dias = ChronoUnit.DAYS.between(
                    cuota.getVencimiento2().plusHours(3).toLocalDate(),
                    cuota.getVencimiento3().plusHours(3).toLocalDate());
            comparar(errores, "días al 3er vencimiento", codigo.substring(48, 51), String.format("%03d", dias));
        }
        return errores;
    }

    private static void comparar(List<String> errores, String campo, String actual, String esperado) {
        if (!Objects.equals(actual, esperado)) {
            errores.add("código de barras inconsistente: " + campo + " " + actual + " (esperado " + esperado + ")");
        }
    }

    private static int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    private static long nvl(Long value) {
        return value == null ? 0L : value;
    }

}
