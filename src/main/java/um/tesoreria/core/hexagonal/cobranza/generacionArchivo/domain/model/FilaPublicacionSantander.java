package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

import java.math.BigDecimal;

/**
 * Fila de la planilla "Guía de Cobros Simple" de Santander (publicación de deuda en efectivo).
 * Las fechas ya vienen como texto {@code dd/MM/yyyy}, que es como las pide la guía de Santander.
 * El segundo vencimiento y su importe son opcionales ({@code null} si no corresponde).
 */
public record FilaPublicacionSantander(
        String nombre,
        String cuit,
        String numeroCliente,
        String tipoDocumento,
        String identificacion,
        String vencimiento1,
        BigDecimal importe1,
        String vencimiento2,
        BigDecimal importe2,
        String observaciones,
        String operacion) {
}