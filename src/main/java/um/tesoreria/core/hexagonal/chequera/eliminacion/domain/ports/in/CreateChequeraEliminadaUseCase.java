package um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;

public interface CreateChequeraEliminadaUseCase {

    ChequeraEliminada createChequeraEliminada(ChequeraEliminada chequeraEliminada);

    ChequeraEliminada createChequeraEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                               java.math.BigDecimal personaId, Integer documentoId,
                                               Integer lectivoId, Integer arancelTipoId, Integer cursoId,
                                               Byte asentado, Integer geograficaId,
                                               java.time.OffsetDateTime fecha, Integer cuotasPagadas,
                                               String observaciones, Integer alternativaId, Byte algoPagado,
                                               Integer tipoImpresionId, String usuarioId);

}
