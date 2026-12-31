package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;

import java.time.OffsetDateTime;
import java.util.List;

public interface SearchProveedorMovimientosOrdenPagoUseCase {

    List<ProveedorMovimientoOrdenPago> search(Request request);

    record Request(OffsetDateTime fechaDesde,
                   OffsetDateTime fechaHasta,
                   OffsetDateTime desde,
                   OffsetDateTime hastaExclusivo,
                   Integer geograficaId,
                   Integer proveedorId) {
    }
}
