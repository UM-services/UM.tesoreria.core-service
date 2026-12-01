package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;

import java.util.List;

public interface FindPagosPlanillaUseCase {

    List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                            Integer geograficaId);

}
