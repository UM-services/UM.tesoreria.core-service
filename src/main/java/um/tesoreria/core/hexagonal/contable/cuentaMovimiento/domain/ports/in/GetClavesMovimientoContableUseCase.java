package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Set;

public interface GetClavesMovimientoContableUseCase {

    /**
     * Claves {@code fechaContable -> ordenContable} existentes a partir de la fecha indicada.
     */
    Map<OffsetDateTime, Set<Integer>> getClavesDesde(OffsetDateTime fechaContableDesde);

}
