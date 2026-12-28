package um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out;

import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoBancoMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoCuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoValorMovimiento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public interface OrdenPagoContableGateway {

    Integer reservarOrdenContable(OffsetDateTime fecha);

    boolean existeAsiento(OffsetDateTime fecha, Integer orden);

    void crearAsiento(OffsetDateTime fecha, Integer orden, String vinculo);

    List<OrdenPagoCuentaMovimiento> findLineasAsiento(OffsetDateTime fecha, Integer orden);

    void crearCuentaMovimiento(OrdenPagoCuentaMovimiento linea);

    void eliminarCuentaMovimiento(Long cuentaMovimientoId);

    boolean existeValorMovimientoPorBanco(Integer valorId, Long numero, Long bancariaIdOrigen);

    OrdenPagoValorMovimiento crearValorMovimiento(OrdenPagoValorMovimiento valor);

    void actualizarAsientoValor(Long valorMovimientoId, OffsetDateTime fechaContable, Integer ordenContable);

    void crearProveedorPago(Long proveedorMovimientoIdPago, Long proveedorMovimientoIdFactura,
                            BigDecimal importeAplicado, OffsetDateTime fechaPago, Byte trazaContable);

    void crearProveedorValor(Long proveedorMovimientoId, Integer orden, Long valorMovimientoId);

    Long siguienteOrdenBanco(Long bancariaId, OffsetDateTime fecha);

    void crearBancoMovimiento(OrdenPagoBancoMovimiento movimiento);

    void actualizarAsientoEntrega(Long entregaId, OffsetDateTime fechaContable, Integer ordenContable);

}
