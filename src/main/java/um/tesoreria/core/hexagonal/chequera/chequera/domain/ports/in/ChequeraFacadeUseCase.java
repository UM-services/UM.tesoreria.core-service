package um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraCuotaPagoData;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.model.ChequeraStatusData;

import java.math.BigDecimal;
import java.util.List;

public interface ChequeraFacadeUseCase {

    void deleteByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId);

    void deleteRowsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void extendDebito(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void track(Long chequeraId);

    List<ChequeraCuotaPagoData> findAllCuotaPagosByChequera(Integer facultadId, Integer tipoChequeraId,
                                                            Long chequeraSerieId, Integer alternativaId);

    ChequeraStatusData constructStatusFromChequera(BigDecimal personaId, Integer facultadId);

}
