package um.tesoreria.core.hexagonal.contable.balance.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.balance.domain.model.ComprobanteReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.CuentaReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorMovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorPagoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorValorReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SaldosCuenta;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ValorMovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ValorReporte;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ContabilidadReportesGateway {

    EjercicioReporte verifyEjercicio(OffsetDateTime desde, OffsetDateTime hasta);

    List<BigDecimal> saldoInicial(BigDecimal cuenta, EjercicioReporte ejercicio, OffsetDateTime desde);

    Map<BigDecimal, SaldosCuenta> saldosPorCuenta(EjercicioReporte ejercicio, OffsetDateTime desde,
                                                  OffsetDateTime hasta);

    List<EjercicioReporte> findAllEjercicios();

    Optional<CuentaReporte> findCuentaByNumero(BigDecimal numeroCuenta);

    List<CuentaReporte> findAllCuentas();

    List<CuentaReporte> findCuentasImputables();

    List<MovimientoReporte> findMovimientosCuenta(BigDecimal numeroCuenta, OffsetDateTime desde,
                                                  OffsetDateTime hasta, Byte apertura);

    List<ComprobanteReporte> findAllComprobantes();

    Optional<ProveedorPagoReporte> findProveedorPagoByFactura(Long proveedorMovimientoIdFactura);

    Optional<ProveedorMovimientoReporte> findProveedorMovimiento(Long proveedorMovimientoId);

    Optional<ValorMovimientoReporte> findValorMovimientoByContable(OffsetDateTime fechaContable,
                                                                   Integer ordenContable);

    Optional<ProveedorValorReporte> findProveedorValorByValorMovimientoId(Long valorMovimientoId);

    Optional<ValorReporte> findValorById(Integer valorId);

}
