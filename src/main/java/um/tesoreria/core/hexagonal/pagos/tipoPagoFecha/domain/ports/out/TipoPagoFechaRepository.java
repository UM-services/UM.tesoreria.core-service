package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaAcreditacion;
import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaPago;

import java.time.OffsetDateTime;
import java.util.List;

public interface TipoPagoFechaRepository {

    List<TipoPagoFechaAcreditacion> findAcreditacionesByFecha(OffsetDateTime fechaAcreditacion);

    List<TipoPagoFechaPago> findPagosByFecha(OffsetDateTime fechaPago);
}
