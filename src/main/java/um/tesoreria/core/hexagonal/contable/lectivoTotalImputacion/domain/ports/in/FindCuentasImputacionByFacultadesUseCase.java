package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.ports.in;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public interface FindCuentasImputacionByFacultadesUseCase {

    record CuentaPorFacultad(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId,
                             BigDecimal numeroCuenta) {
    }

    List<CuentaPorFacultad> findByFacultades(Collection<Integer> facultadIds);
}
