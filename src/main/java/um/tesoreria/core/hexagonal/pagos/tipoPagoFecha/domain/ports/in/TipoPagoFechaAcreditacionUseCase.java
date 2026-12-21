package um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.tipoPagoFecha.domain.model.TipoPagoFechaAcreditacion;

import java.time.OffsetDateTime;
import java.util.List;

public interface TipoPagoFechaAcreditacionUseCase {
    List<TipoPagoFechaAcreditacion> findAllByFechaAcreditacion(OffsetDateTime fechaAcreditacion);
}
