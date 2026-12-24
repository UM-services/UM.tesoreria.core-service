package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoPlanilla;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;

import java.util.List;

public interface JpaChequeraPagoRepositoryCustom {

    List<ChequeraPagoEntity> findWithGraphByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn(
            Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);

    List<ChequeraPagoPlanilla> findPlanilla(Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);

}
