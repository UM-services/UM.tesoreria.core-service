package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.ClaveMovimientoContable;

import java.time.OffsetDateTime;
import java.util.Set;

public interface JpaCuentaMovimientoRepositoryCustom {

    Set<ClaveMovimientoContable> findClavesDesde(OffsetDateTime fechaContableDesde);

}
