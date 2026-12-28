package um.tesoreria.core.hexagonal.pagos.entrega.domain.model;

import java.time.OffsetDateTime;

public record EntregaAjusteCosto(
        Long proveedorArticuloId,
        OffsetDateTime fechaContable,
        Integer ordenContable) {
}
