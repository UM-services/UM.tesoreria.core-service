package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Datos identificatorios de la cuota y de su chequera para poder ubicarla cuando una generación
 * informa una inconsistencia (código de barras inválido, importes/vencimientos inconsistentes,
 * débito sin cuota, etc.).
 *
 * <p>Replica lo que el legacy mostraba en el grid de {@code frmGenerarPMC}: facultad, tipo,
 * chequera (serie), lugar (geográfica), lectivo, persona, producto, cuota y vencimiento; se
 * agregan documento, importe y código de barras para el diagnóstico.</p>
 */
public record CuotaReferencia(
        Long chequeraId,
        Integer facultadId,
        String facultadNombre,
        Integer tipoChequeraId,
        String tipoChequeraNombre,
        Long chequeraSerieId,
        String geograficaNombre,
        String lectivoNombre,
        BigDecimal personaId,
        Integer documentoId,
        String personaNombre,
        Integer productoId,
        String productoNombre,
        Integer alternativaId,
        Integer cuotaId,
        Integer mes,
        Integer anho,
        OffsetDateTime vencimiento1,
        BigDecimal importe1,
        String codigoBarras) {
}
