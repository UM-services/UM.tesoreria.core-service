package um.tesoreria.core.hexagonal.contable.contabilidad.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.CuentaMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EjercicioContable;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EntregaData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.EntregaDetalleData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.ProveedorMovimientoData;
import um.tesoreria.core.hexagonal.contable.contabilidad.domain.model.SumaCuentaData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface ContabilidadGateway {

    Optional<EjercicioContable> findEjercicioByFecha(LocalDate fecha);

    List<SumaCuentaData> sumarPorCuenta(OffsetDateTime desde, OffsetDateTime hasta, Byte apertura);

    List<CuentaMovimientoData> findAllByNumeroCuentaAndFechaContableBetweenAndApertura(BigDecimal numeroCuenta,
                                                                                      OffsetDateTime desde,
                                                                                      OffsetDateTime hasta,
                                                                                      Byte apertura);

    List<CuentaMovimientoData> findAllByAsiento(OffsetDateTime fechaContable, Integer ordenContable,
                                                Integer itemDesde, Integer debita);

    void deleteCuentaMovimientoAsiento(OffsetDateTime fechaContable, Integer ordenContable);

    void deleteCuentaMovimientoAsiento(OffsetDateTime fechaContable, Integer ordenContable, Integer comprobanteId);

    void deleteAllCuentaMovimientoByIdIn(List<Long> cuentaMovimientoIds);

    Long createCuentaMovimiento(CuentaMovimientoData cuentaMovimiento);

    void moveCuentaMovimiento(Long cuentaMovimientoId, OffsetDateTime fechaContable, Integer ordenContable);

    boolean hasContra(OffsetDateTime fechaContable, Integer ordenContable);

    void markContra(OffsetDateTime fechaContable, Integer ordenContable, OffsetDateTime fechaContra,
                    Integer ordenContra);

    void createAsiento(OffsetDateTime fecha, Integer orden, String vinculo, Long trackId);

    void deleteAsiento(OffsetDateTime fecha, Integer orden);

    boolean existsComprobanteTipoTransaccion(Integer tipoTransaccionId);

    Integer reservarOrdenContable(OffsetDateTime fecha);

    List<Long> findProveedorMovimientoIdsForCostAdjustment();

    Optional<ProveedorMovimientoData> findProveedorMovimiento(Long proveedorMovimientoId);

    List<EntregaDetalleData> findEntregaDetallesByProveedorArticuloId(Long proveedorArticuloId);

    Optional<EntregaData> findEntrega(Long entregaId);

    void updateEntregaAsiento(Long entregaId, OffsetDateTime fechaContable, Integer ordenContable);

}
