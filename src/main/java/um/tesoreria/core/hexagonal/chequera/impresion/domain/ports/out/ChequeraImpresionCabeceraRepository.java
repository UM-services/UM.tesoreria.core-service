package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionCabecera;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ChequeraImpresionCabeceraRepository {

    ChequeraImpresionCabecera save(ChequeraImpresionCabecera cabecera);
    Optional<ChequeraImpresionCabecera> findFirstByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    List<ChequeraImpresionCabecera> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdOrderByChequeraImpresionCabeceraIdDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    void deleteAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds);

}
