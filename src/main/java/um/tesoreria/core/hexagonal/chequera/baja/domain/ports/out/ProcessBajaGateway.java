package um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.baja.domain.model.BajaProceso;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.ChequeraSerieBajaData;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.CuotaProcesoBaja;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ProcessBajaGateway {
    Optional<ChequeraSerieBajaData> findChequeraSerie(Integer facultadId, Integer tipoChequeraId,
                                                     Long chequeraSerieId);
    List<CuotaProcesoBaja> findCuotasByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    List<CuotaProcesoBaja> findPendientesBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                              Integer alternativaId);
    void updateCuotaBaja(Long chequeraCuotaId, byte baja);
    List<Long> findDebitoIdsAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                      Integer productoId, Integer alternativaId, Integer cuotaId);
    void updateDebitoFechaBaja(Long debitoId, OffsetDateTime fechaBaja);
    Optional<Long> findBajaIdByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    void saveBaja(BajaProceso baja);
}
