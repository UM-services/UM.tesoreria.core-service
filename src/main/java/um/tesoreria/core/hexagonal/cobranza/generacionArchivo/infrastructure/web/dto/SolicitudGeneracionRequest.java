package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.infrastructure.web.dto;

import java.math.BigDecimal;

public record SolicitudGeneracionRequest(
        String desde,
        String hasta,
        Integer grupo,
        Boolean soloSantander,
        Boolean soloOtrosBancos,
        BigDecimal descuento,
        BigDecimal personaId,
        Integer documentoId,
        String tipoPublicacion) {

    /** Pedido sin tipo de publicación (Santander Efectivo usa ONLINE). */
    public SolicitudGeneracionRequest(String desde, String hasta, Integer grupo, Boolean soloSantander,
                                      Boolean soloOtrosBancos, BigDecimal descuento, BigDecimal personaId,
                                      Integer documentoId) {
        this(desde, hasta, grupo, soloSantander, soloOtrosBancos, descuento, personaId, documentoId, null);
    }

}