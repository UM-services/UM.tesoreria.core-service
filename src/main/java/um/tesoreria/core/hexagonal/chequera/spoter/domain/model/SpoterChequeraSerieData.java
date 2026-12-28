package um.tesoreria.core.hexagonal.chequera.spoter.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record SpoterChequeraSerieData(Long chequeraId, Integer facultadId, Integer tipoChequeraId,
                                      Long chequeraSerieId, BigDecimal personaId, Integer documentoId,
                                      Integer lectivoId, Integer arancelTipoId, Integer cursoId, Byte asentado,
                                      Integer geograficaId, OffsetDateTime fecha, Integer cuotasPagadas,
                                      String observaciones, Integer alternativaId, Byte algoPagado,
                                      Integer tipoImpresionId, Byte flagPayperTic, String usuarioId,
                                      Byte enviado, Byte retenida, Long version, Byte hpum,
                                      BigDecimal becaPorcentaje, String becaResolucion,
                                      OffsetDateTime becaFecha, Long becaUserId) {
}
