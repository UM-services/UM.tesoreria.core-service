package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.application.layout;

import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.CuotaDeuda;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Reglas de la tabla de la "Guía de Cobros Simple v3" de Santander (publicación de deuda en efectivo).
 * El tipo de publicación y el acuerdo de recaudación (2) de la cabecera de la guía no van en el archivo.
 *
 * <ul>
 *   <li>Nombre: hasta 30 caracteres alfanuméricos, sin caracteres especiales.</li>
 *   <li>CUIT/CUIL: 11 dígitos, sin guiones ni espacios.</li>
 *   <li>Número de cliente: hasta 15 caracteres.</li>
 *   <li>Identificación del documento: hasta 15 alfanuméricos; se usa el mismo identificador de
 *       factura que PagoMisCuentas y Click de Pagos, para conciliar los pagos con la misma clave.</li>
 *   <li>Vencimientos: {@code dd/MM/yyyy}; el segundo se informa sólo si es posterior al primero.
 *       Santander sólo admite dos vencimientos. La guía pide un primer vencimiento posterior a la fecha
 *       de publicación, pero por pedido de Tesorería se publican también cuotas de períodos pasados.</li>
 *   <li>Observaciones: hasta 18 caracteres.</li>
 * </ul>
 */
public final class SantanderEfectivoLayout {

    public static final String TIPO_DOCUMENTO_FACTURA = "FC";
    public static final String OPERACION_ALTA = "Alta";
    public static final String CONTENT_TYPE_XLSX =
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    static final int MAX_NOMBRE = 30;
    static final int MAX_CLIENTE = 15;
    static final int MAX_OBSERVACIONES = 18;

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private SantanderEfectivoLayout() {
    }

    /**
     * Motivo por el cual la cuota no se publica, o {@code null} si es publicable. Se publican todas las
     * cuotas del período que no estén pagadas ni dadas de baja, también las de períodos ya vencidos.
     */
    public static String motivoExclusion(CuotaDeuda cuota) {
        if (cuota.getPagado() != null && cuota.getPagado() != 0) {
            return "La cuota está pagada";
        }
        if (cuota.getBaja() != null && cuota.getBaja() != 0) {
            return "La cuota está dada de baja";
        }
        if (cuota.getImporte1() == null || cuota.getImporte1().compareTo(BigDecimal.ZERO) <= 0) {
            return "Sin importe a publicar";
        }
        if (cuota.getVencimiento1() == null) {
            return "Sin primer vencimiento";
        }
        return null;
    }

    public static FilaPublicacionSantander fila(CuotaDeuda cuota, String cuit, String numeroCliente) {
        boolean conSegundo = tieneSegundoVencimiento(cuota);
        return new FilaPublicacionSantander(
                limpiarTexto(cuota.getPersonaNombre(), MAX_NOMBRE),
                cuit,
                numeroCliente,
                TIPO_DOCUMENTO_FACTURA,
                FacturacionLayout.idFactura(cuota),
                fecha(cuota.getVencimiento1()),
                cuota.getImporte1(),
                conSegundo ? fecha(cuota.getVencimiento2()) : null,
                conSegundo ? cuota.getImporte2() : null,
                observaciones(cuota),
                OPERACION_ALTA);
    }

    public static String filename(OffsetDateTime hoy) {
        return "SantanderEfectivo_" + LayoutFormat.fecha(hoy, "yyyyMMdd") + ".xlsx";
    }

    /**
     * Quita acentos y signos, pasa a mayúsculas y recorta: la guía no soporta caracteres especiales.
     */
    static String limpiarTexto(String valor, int maximo) {
        if (valor == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(valor, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String limpio = sinAcentos.toUpperCase().replaceAll("[^A-Z0-9 ]", " ").replaceAll("\\s+", " ").trim();
        return limpio.length() <= maximo ? limpio : limpio.substring(0, maximo).trim();
    }

    private static boolean tieneSegundoVencimiento(CuotaDeuda cuota) {
        return cuota.getVencimiento2() != null
                && cuota.getImporte2() != null
                && cuota.getImporte2().compareTo(BigDecimal.ZERO) > 0
                && cuota.getVencimiento2().toLocalDate().isAfter(cuota.getVencimiento1().toLocalDate());
    }

    private static String observaciones(CuotaDeuda cuota) {
        if (cuota.getMes() == null || cuota.getAnho() == null) {
            return "";
        }
        String texto = String.format("%02d/%d", cuota.getMes(), cuota.getAnho());
        return texto.length() <= MAX_OBSERVACIONES ? texto : texto.substring(0, MAX_OBSERVACIONES);
    }

    private static String fecha(OffsetDateTime valor) {
        LocalDate fecha = valor.toLocalDate();
        return fecha.format(FECHA);
    }

}