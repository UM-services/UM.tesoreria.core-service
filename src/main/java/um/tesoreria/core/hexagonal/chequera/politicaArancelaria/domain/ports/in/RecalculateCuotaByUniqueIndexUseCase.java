package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaCuota;

public interface RecalculateCuotaByUniqueIndexUseCase {
    PoliticaArancelariaCuota recalculateCuota(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                       Integer productoId, Integer alternativaId, Integer cuotaId, Integer plazo);
}
