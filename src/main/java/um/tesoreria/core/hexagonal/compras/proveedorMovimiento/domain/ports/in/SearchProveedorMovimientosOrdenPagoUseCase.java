package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoOrdenPago;

import java.time.OffsetDateTime;
import java.util.List;

public interface SearchProveedorMovimientosOrdenPagoUseCase {

    /** Ids de las órdenes de pago del período, sin traer la cabecera. */
    List<Long> searchIds(Request request);

    /** Cabeceras de las órdenes pedidas, por número descendente. */
    List<ProveedorMovimientoOrdenPago> search(Filtro filtro);

    record Request(OffsetDateTime fechaDesde,
                   OffsetDateTime fechaHasta,
                   OffsetDateTime desde,
                   OffsetDateTime hastaExclusivo,
                   Integer geograficaId,
                   Integer proveedorId) {
    }

    /**
     * Sin {@code texto} trae todas las órdenes de {@code proveedorMovimientoIds}; con {@code texto},
     * sólo las que lo contienen en el beneficiario o el concepto y las de {@code idsPorTitular}, que
     * ya coinciden por el titular de un valor.
     */
    record Filtro(List<Long> proveedorMovimientoIds, String texto, List<Long> idsPorTitular) {
    }
}
