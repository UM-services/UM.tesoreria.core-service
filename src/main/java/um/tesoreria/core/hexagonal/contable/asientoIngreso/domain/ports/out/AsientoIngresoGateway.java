package um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoAsiento;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.CuentaIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.EjercicioIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.ItemAsientoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.MovimientoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.PagoIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.TipoChequeraResumen;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.TipoPagoResumen;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AsientoIngresoGateway {

    List<TipoPagoResumen> findTiposPago();

    String facultadNombre(Integer facultadId);

    String lectivoNombre(Integer lectivoId);

    TipoChequeraResumen tipoChequera(Integer tipoChequeraId);

    String productoNombre(Integer productoId);

    String geograficaNombre(Integer geograficaId);

    Optional<EjercicioIngreso> findEjercicioByFecha(LocalDate fecha);

    List<PagoIngreso> findPagos(Integer tipoPagoId, OffsetDateTime fecha);

    List<ItemAsientoIngreso> findItems(Integer tipoPagoId, OffsetDateTime fecha);

    List<MovimientoIngreso> findMovimientos(OffsetDateTime fecha, Integer orden, int itemDesde, int debita);

    Optional<AsientoIngresoAsiento> findAsiento(OffsetDateTime fecha, Integer orden);

    void crearAsiento(OffsetDateTime fecha, Integer orden, String vinculo);

    void eliminarAsiento(Long asientoId);

    List<CuentaIngreso> findCuentas(List<BigDecimal> numerosCuenta);

    void crearMovimiento(OffsetDateTime fecha, Integer orden, Integer item, MovimientoIngreso movimiento);

    void eliminarMovimientos(List<Long> cuentaMovimientoIds);

    Integer reservarOrden(OffsetDateTime fecha);
}
