package um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraAlternativaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraTotalReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ControlReemplazo;

import java.util.List;
import java.util.Optional;

public interface ChequeraReemplazoGateway {

    Optional<ChequeraSerieReemplazo> findSerie(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraTotalReemplazo> findTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraAlternativaReemplazo> findAlternativas(Integer facultadId, Integer tipoChequeraId,
                                                        Long chequeraSerieId);

    List<ChequeraCuotaReemplazo> findCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraPagoReemplazo> findPagos(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    Long crearSerie(ChequeraSerieReemplazo serie);

    void crearTotales(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                      List<ChequeraTotalReemplazo> totales);

    void crearAlternativas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                           List<ChequeraAlternativaReemplazo> alternativas);

    void crearCuotas(Long chequeraId, List<ChequeraCuotaReemplazo> cuotas);

    void crearPagos(List<ChequeraPagoReemplazo> pagos);

    ControlReemplazo findOrCreateControl(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void updateControl(ControlReemplazo control);

    void deleteRowsByChequera(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
