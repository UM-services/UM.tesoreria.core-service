package um.tesoreria.core.hexagonal.pagos.entrega.domain.ports.in;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface EntregaComandoUseCase {

    Long createEntrega(OffsetDateTime fecha, Integer ubicacionId, OffsetDateTime fechaContable,
                       Integer ordenContable, String tipo, Long trackId);

    void deleteEntrega(Long entregaId);

    Long createEntregaDetalle(Long entregaId, Long articuloId, Long proveedorMovimientoId, Integer orden,
                              String concepto, BigDecimal cantidad, Long trackId);

    void deleteEntregaDetalle(Long entregaDetalleId);
}
