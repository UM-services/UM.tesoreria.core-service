package um.tesoreria.core.hexagonal.pagos.pago.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.pago.domain.model.ItemAsiento;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.Pago;
import um.tesoreria.core.hexagonal.pagos.pago.domain.model.PagoMercadoPago;

import java.time.OffsetDateTime;
import java.util.List;

public interface PagoConsultaUseCase {

    List<Pago> getPagos(Integer tipoPagoId, OffsetDateTime fecha);

    List<ItemAsiento> getItems(Integer tipoPagoId, OffsetDateTime fecha);

    PagoMercadoPago registraPagoMP(Long mercadoPagoContextId);
}
