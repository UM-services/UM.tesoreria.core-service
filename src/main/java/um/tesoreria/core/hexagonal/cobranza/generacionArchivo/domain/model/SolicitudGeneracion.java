package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Pedido de previsualización o de generación de un archivo. {@code personaId} y {@code documentoId} son un
 * filtro opcional (hoy sólo lo usa Santander Efectivo): el número (DNI o legajo) y el tipo de documento de
 * una persona. Sin filtro se genera todo el rango.
 */
public record SolicitudGeneracion(
        CanalGeneracion canal,
        OffsetDateTime desde,
        OffsetDateTime hasta,
        Integer grupo,
        boolean soloSantander,
        boolean soloOtrosBancos,
        BigDecimal descuento,
        BigDecimal personaId,
        Integer documentoId) {

    /** Pedido sin filtro de persona: genera todo el rango. */
    public SolicitudGeneracion(CanalGeneracion canal, OffsetDateTime desde, OffsetDateTime hasta,
                               Integer grupo, boolean soloSantander, boolean soloOtrosBancos,
                               BigDecimal descuento) {
        this(canal, desde, hasta, grupo, soloSantander, soloOtrosBancos, descuento, null, null);
    }

    public BigDecimal descuentoConDefault() {
        return descuento == null ? BigDecimal.ZERO : descuento;
    }

}