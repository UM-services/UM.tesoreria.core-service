/**
 * 
 */
package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.persistence.entity.ProveedorMovimientoEntity;

/**
 * @author daniel
 *
 */
@Repository
public interface JpaProveedorMovimientoRepository extends JpaRepository<ProveedorMovimientoEntity, Long>, JpaProveedorMovimientoRepositoryCustom {

	List<ProveedorMovimientoEntity> findAllByComprobanteIdAndFechaComprobanteBetween(Integer comprobanteId,
	                                                                                 OffsetDateTime fechaInicio, OffsetDateTime fechaFinal);

	List<ProveedorMovimientoEntity> findAllByProveedorMovimientoIdIn(List<Long> proveedorMovimientoIds, Sort sort);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	List<ProveedorMovimientoEntity> readAllByProveedorMovimientoIdInOrderByProveedorMovimientoIdAsc(List<Long> ids);

	List<ProveedorMovimientoEntity> findAllByComprobanteIdAndPrefijoAndFechaAnulacionNotNull(Integer comprobanteId,
	                                                                                         Integer prefijo);

	List<ProveedorMovimientoEntity> findAllByComprobanteIdAndPrefijoAndNetoSinDescuentoAndNombreBeneficiarioStartingWithAndConceptoStartingWith(
			Integer comprobanteId, Integer prefijo, BigDecimal netoSinDescuento, String nombreBeneficiario,
			String concepto);

	List<ProveedorMovimientoEntity> findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndFechaAnulacionIsNull(
			Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta, List<Integer> comprobanteIds);

	List<ProveedorMovimientoEntity> findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndGeograficaIdAndFechaAnulacionIsNull(
			Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta, List<Integer> comprobanteIds,
			Integer geograficaId);

	List<ProveedorMovimientoEntity> findAllByProveedorId(Integer proveedorId);

	List<ProveedorMovimientoEntity> findAllByProveedorIdAndGeograficaId(Integer proveedorId, Integer geograficaId);

	List<ProveedorMovimientoEntity> findAllByProveedorIdAndFechaComprobanteBetween(
			Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta);

	List<ProveedorMovimientoEntity> findAllByProveedorIdAndFechaComprobanteBetweenAndGeograficaId(
			Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta, Integer geograficaId);

	List<ProveedorMovimientoEntity> findAllByFechaComprobanteBetweenAndFechaAnulacionIsNullAndComprobanteIdNotOrderByNombreBeneficiario(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta, Integer comprobanteId);

	Optional<ProveedorMovimientoEntity> findByProveedorMovimientoId(Long proveedorMovimientoId);

	Optional<ProveedorMovimientoEntity> findByProveedorMovimientoIdAndComprobanteId(Long proveedorMovimientoId,
	                                                                                 Integer comprobanteId);

	Optional<ProveedorMovimientoEntity> findByPrefijoAndNumeroComprobanteAndComprobanteIdIn(Integer prefijo, Long numeroComprobante, List<Integer> comprobanteIds);

	Optional<ProveedorMovimientoEntity> findFirstByProveedorIdAndComprobanteIdAndPrefijoAndNumeroComprobante(
			Integer proveedorId, Integer comprobanteId, Integer prefijo, Long numeroComprobante);

	Optional<ProveedorMovimientoEntity> findTopByPrefijoAndComprobanteIdInOrderByNumeroComprobanteDesc(Integer prefijo, List<Integer> comprobanteIds);

	Optional<ProveedorMovimientoEntity> findFirstByFechaContableOrderByOrdenContableDesc(OffsetDateTime fechaContable);

    void deleteByProveedorMovimientoId(Long proveedorMovimientoId);

}
