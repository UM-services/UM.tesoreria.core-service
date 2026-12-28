package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** Alta y actualización de series con los datos que maneja la emisión de chequeras. */
public interface EmisionChequeraSerieUseCase {

    ChequeraSerie crear(DatosSerie datos);

    ChequeraSerie actualizar(Long chequeraId, DatosSerie datos);

    record DatosSerie(
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            BigDecimal personaId,
            Integer documentoId,
            Integer lectivoId,
            Integer arancelTipoId,
            Integer cursoId,
            Integer geograficaId,
            OffsetDateTime fecha,
            Integer alternativaId,
            String usuarioId,
            Byte hpum,
            BigDecimal becaPorcentaje,
            String becaResolucion,
            OffsetDateTime becaFecha,
            Long becaUserId,
            Integer cuotasPagadas,
            Byte algoPagado,
            Byte retenida,
            Byte asentado,
            String observaciones,
            Integer tipoImpresionId,
            Byte flagPayperTic,
            Byte enviado,
            Long version) {
    }
}
