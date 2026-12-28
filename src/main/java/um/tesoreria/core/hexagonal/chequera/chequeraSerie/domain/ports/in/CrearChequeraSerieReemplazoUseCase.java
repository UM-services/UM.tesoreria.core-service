package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface CrearChequeraSerieReemplazoUseCase {

    Long crear(Solicitud solicitud);

    record Solicitud(
            Integer facultadId,
            Integer tipoChequeraId,
            Long chequeraSerieId,
            BigDecimal personaId,
            Integer documentoId,
            Integer lectivoId,
            Integer arancelTipoId,
            Integer cursoId,
            Byte asentado,
            Integer geograficaId,
            OffsetDateTime fecha,
            Integer cuotasPagadas,
            String observaciones,
            Integer alternativaId,
            Byte algoPagado,
            Integer tipoImpresionId,
            String usuarioId) {
    }
}
