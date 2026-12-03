package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

/**
 * Tipo de publicación de la planilla de Santander Efectivo, que se escribe en la celda B11 de la hoja.
 * {@code ONLINE} publica la deuda en línea; {@code BATCH} reemplaza lo ya publicado por lo que se envía
 * (borra lo que no se vuelva a incluir).
 */
public enum TipoPublicacionSantander {

    ONLINE("ONLINE"),
    BATCH("BATCH");

    private final String etiqueta;

    TipoPublicacionSantander(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Texto que lleva la planilla. */
    public String etiqueta() {
        return etiqueta;
    }

    /** Sin valor se publica ONLINE. Con un valor que no es ONLINE ni BATCH se rechaza el pedido. */
    public static TipoPublicacionSantander desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return ONLINE;
        }
        for (TipoPublicacionSantander tipo : values()) {
            if (tipo.etiqueta.equalsIgnoreCase(texto.trim())) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Tipo de publicación inválido: " + texto + " (ONLINE o BATCH)");
    }

}