package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.DeudaChequera;

import java.math.BigDecimal;

public interface CalculateDeudaUseCase {

    DeudaChequera calculateDeuda(SerieDeuda chequeraSerie);

    DeudaChequera calculateDeudaExtended(SerieDeuda chequeraSerie);

    record SerieDeuda(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer tipoChequeraId,
                      Long chequeraSerieId, Integer lectivoId, Integer alternativaId, Long chequeraId) {
    }
}
