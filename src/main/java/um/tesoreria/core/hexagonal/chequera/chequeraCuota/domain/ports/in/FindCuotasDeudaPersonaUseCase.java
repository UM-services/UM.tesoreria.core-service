package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;

import java.util.List;

public interface FindCuotasDeudaPersonaUseCase {

    List<ChequeraCuotaDeudaPersona> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);
}
