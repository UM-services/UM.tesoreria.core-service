package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out;

import java.math.BigDecimal;
import java.util.Optional;

public interface FacultadPagoCuentaPort {

    Optional<BigDecimal> findCuentaByFacultadIdAndTipoPagoId(Integer facultadId, Integer tipoPagoId);
}
