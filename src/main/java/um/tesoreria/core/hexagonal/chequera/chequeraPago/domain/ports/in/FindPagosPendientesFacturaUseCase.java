package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPago;

import java.time.OffsetDateTime;
import java.util.List;

public interface FindPagosPendientesFacturaUseCase {

    List<ChequeraPago> findPagosPendientesFactura(OffsetDateTime fechaPago);

    /** Pagos del rango {@code [fechaDesde, fechaHasta)} que todavía no tienen factura. */
    List<ChequeraPago> findPagosPendientesFactura(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta);

}
