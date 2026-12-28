/**
 *
 */
package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.infrastructure.persistence.entity.CuentaMovimientoEntity;

/**
 * @author daniel
 *
 */
public interface JpaCuentaMovimientoRepository extends JpaRepository<CuentaMovimientoEntity, Long>, JpaCuentaMovimientoRepositoryCustom {

	List<CuentaMovimientoEntity> findAllByNumeroCuenta(BigDecimal numeroCuenta);

	List<CuentaMovimientoEntity> findAllByNumeroCuentaAndFechaContableBetweenAndApertura(BigDecimal numeroCuenta,
																						 OffsetDateTime desde, OffsetDateTime hasta, Byte apertura, Sort sort);

	/**
	 * Cuenta, sentido e importe de todos los movimientos de un rango de fechas y tipo de asiento (apertura sí/no),
	 * en una sola consulta. La proyección cerrada trae sólo esas tres columnas, sin cargar la entidad ni sus relaciones.
	 */
	List<MovimientoImporteProjection> findAllByFechaContableBetweenAndApertura(OffsetDateTime desde,
																			   OffsetDateTime hasta, Byte apertura);

	/**
	 * Líneas de un rango semiabierto [desde, hasta), con proyección cerrada: una sola consulta, sin las relaciones de
	 * la entidad. {@code limit} acota las filas leídas.
	 */
	List<LineaMovimientoProjection> findAllByFechaContableGreaterThanEqualAndFechaContableLessThan(OffsetDateTime desde,
																								  OffsetDateTime hasta, Sort sort, Limit limit);

	long countByFechaContableGreaterThanEqualAndFechaContableLessThan(OffsetDateTime desde, OffsetDateTime hasta);

	/** Líneas de un asiento: orden contable dentro de un rango semiabierto [desde, hasta), con la misma proyección. */
	List<LineaMovimientoProjection> findAllByFechaContableGreaterThanEqualAndFechaContableLessThanAndOrdenContable(
			OffsetDateTime desde, OffsetDateTime hasta, Integer ordenContable, Sort sort);

	List<CuentaMovimientoEntity> findAllByFechaContableAndOrdenContableAndItemGreaterThanEqual(
			OffsetDateTime fechaContable, Integer ordenContable, Integer item, Sort sort);

	List<CuentaMovimientoEntity> findAllByFechaContableAndOrdenContableAndDebitaAndItemGreaterThanEqual(
			OffsetDateTime fechaContable, Integer ordenContable, Byte debita, Integer item, Sort sort);

	List<CuentaMovimientoEntity> findAllByProveedorMovimientoId(Long proveedorMovimientoId, Sort sort);

	Optional<CuentaMovimientoEntity> findTopByNumeroCuenta(BigDecimal numeroCuenta);

	Optional<CuentaMovimientoEntity> findTopByFechaContableOrderByOrdenContableDesc(OffsetDateTime fechaContable);

	boolean existsByFechaContableBetween(OffsetDateTime desde, OffsetDateTime hasta);

	boolean existsByProveedorMovimientoIdOrProveedorMovimientoIdOrdenPago(Long proveedorMovimientoId,
	                                                                       Long proveedorMovimientoIdOrdenPago);

	Optional<CuentaMovimientoEntity> findByCuentaMovimientoId(Long cuentaMovimientoId);

	void deleteAllByFechaContableAndOrdenContable(OffsetDateTime fechaContable, Integer ordenContable);

	void deleteByCuentaMovimientoId(Long cuentaMovimientoId);

	void deleteAllByCuentaMovimientoIdIn(List<Long> cuentaMovimientoIds);

}