package um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import java.util.Collection;
import java.util.List;

public interface ChequeraImpresionDetalleRepository {

    List<ChequeraImpresionDetalle> saveAll(List<ChequeraImpresionDetalle> detalles);
    List<ChequeraImpresionDetalle> findAllByChequeraImpresionCabeceraId(Long chequeraImpresionCabeceraId);
    List<ChequeraImpresionDetalle> findAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds);
    void deleteAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds);

}
