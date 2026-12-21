package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import java.time.OffsetDateTime;

public interface CuotaActivaImpagaLookupPort {
    boolean existsActivaImpagaPrevia(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                     Integer alternativaId, OffsetDateTime fechaDesdePrimerVencimiento);
}
