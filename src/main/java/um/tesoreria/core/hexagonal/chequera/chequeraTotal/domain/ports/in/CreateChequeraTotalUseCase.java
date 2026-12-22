package um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;

import java.math.BigDecimal;
import java.util.List;

public interface CreateChequeraTotalUseCase {
    List<ChequeraTotal> createAll(List<ChequeraTotal> chequeraTotals);

    record NuevaChequeraTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                              Integer productoId, BigDecimal total, BigDecimal pagado) {
    }

    List<ChequeraTotal> createAllDatos(List<NuevaChequeraTotal> datos);
}
