package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface SpoterChequeraSerieUseCase {

    record SpoterSerieResult(Long chequeraId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                             BigDecimal personaId, Integer documentoId, Integer lectivoId, Integer arancelTipoId,
                             Integer cursoId, Byte asentado, Integer geograficaId, OffsetDateTime fecha,
                             Integer cuotasPagadas, String observaciones, Integer alternativaId, Byte algoPagado,
                             Integer tipoImpresionId, Byte flagPayperTic, String usuarioId, Byte enviado,
                             Byte retenida, Long version, Byte hpum, BigDecimal becaPorcentaje,
                             String becaResolucion, OffsetDateTime becaFecha, Long becaUserId) {
    }

    long findLastChequeraSerieIdForControl(Integer facultadId, Integer tipoChequeraId);

    void addControl(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    SpoterSerieResult createSpoterSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                        BigDecimal personaId, Integer documentoId, Integer lectivoId,
                                        Integer cursoId, Integer geograficaId, Long build, OffsetDateTime fecha);
}
