package um.tesoreria.core.hexagonal.pagos.entrega.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAjusteCosto;

import java.time.OffsetDateTime;
import java.util.List;

public interface JpaEntregaDetalleRepositoryCustom {

    List<EntregaAjusteCosto> findAjusteCostoByFechaContableGreaterThanEqual(OffsetDateTime fechaContableDesde);

}
