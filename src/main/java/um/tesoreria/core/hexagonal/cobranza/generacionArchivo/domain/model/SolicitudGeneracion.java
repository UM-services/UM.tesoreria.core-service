package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Pedido de previsualización o de generación de un archivo. {@code personaId} y {@code documentoId} son un
 * filtro opcional (hoy sólo lo usa Santander Efectivo): el número (DNI o legajo) y el tipo de documento de
 * una persona. Sin filtro se genera todo el rango. {@code tipoPublicacion} también es sólo de Santander
 * Efectivo (ONLINE o BATCH); sin valor se usa ONLINE.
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
        Integer documentoId,
        TipoPublicacionSantander tipoPublicacion) {

    /** Pedido con filtro de persona y sin tipo de publicación (se usa ONLINE). */
    public SolicitudGeneracion(CanalGeneracion canal, OffsetDateTime desde, OffsetDateTime hasta,
                               Integer grupo, boolean soloSantander, boolean soloOtrosBancos,
                               BigDecimal descuento, BigDecimal personaId, Integer documentoId) {
        this(canal, desde, hasta, grupo, soloSantander, soloOtrosBancos, descuento, personaId, documentoId,
                null);
    }

    /** Pedido sin filtro de persona: genera todo el rango. */
    public SolicitudGeneracion(CanalGeneracion canal, OffsetDateTime desde, OffsetDateTime hasta,
                               Integer grupo, boolean soloSantander, boolean soloOtrosBancos,
                               BigDecimal descuento) {
        this(canal, desde, hasta, grupo, soloSantander, soloOtrosBancos, descuento, null, null, null);
    }

    public TipoPublicacionSantander tipoPublicacionConDefault() {
        return tipoPublicacion == null ? TipoPublicacionSantander.ONLINE : tipoPublicacion;
    }

    public BigDecimal descuentoConDefault() {
        return descuento == null ? BigDecimal.ZERO : descuento;
    }

}