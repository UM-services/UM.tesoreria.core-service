package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.entrega.domain.model.EntregaAjusteCosto;

import java.time.OffsetDateTime;
import java.util.List;

public interface GetEntregasAjusteCostoUseCase {

    List<EntregaAjusteCosto> getEntregasAjusteCosto(OffsetDateTime fechaContableDesde);

}
