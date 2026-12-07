/**
 * 
 */
package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.model.internal.CuotaPeriodoDto;

/**
 * @author daniel
 *
 */
public interface JpaChequeraCuotaRepository extends JpaRepository<ChequeraCuotaEntity, Long> {

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

	/**
	 * Proyección liviana para evaluar inconsistencias sin cargar las asociaciones EAGER.
	 * El texto "Resumen" sólo describe la consulta; el filtro real es por vencimiento1.
	 */
	List<ChequeraCuotaInconsistenciaProjection> findResumenByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta);

	@EntityGraph(attributePaths = {
		"producto", "facultad",
		"tipoChequera", "tipoChequera.geografica", "tipoChequera.claseChequera",
		"chequeraSerie", "chequeraSerie.facultad", "chequeraSerie.tipoChequera",
		"chequeraSerie.tipoChequera.geografica", "chequeraSerie.tipoChequera.claseChequera",
		"chequeraSerie.persona", "chequeraSerie.domicilio",
		"chequeraSerie.lectivo", "chequeraSerie.arancelTipo", "chequeraSerie.geografica"
	})
	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Sort sort);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Byte baja,
			Byte pagado, OffsetDateTime referencia, BigDecimal importe);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndChequeraSerieLectivoIdAndChequeraSerieGeograficaIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
			Integer facultadId, Integer lectivoId, Integer geograficaId, Byte baja, Byte pagado,
			OffsetDateTime referencia, BigDecimal importe);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieLectivoIdAndChequeraSerieGeograficaIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
			Integer facultadId, Integer tipoChequeraId, Integer lectivoId, Integer geograficaId, Byte baja,
			Byte pagado, OffsetDateTime referencia, BigDecimal importe);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndProductoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Integer productoId, Byte baja,
			Byte pagado, OffsetDateTime referencia, BigDecimal importe);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndImporte1GreaterThan(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, BigDecimal importe1,
			Sort sort);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndImporte1GreaterThan(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Byte baja, BigDecimal importe1,
			Sort sort);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Byte baja);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndPagado(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Byte pagado);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndPagadoAndBajaAndCompensadaAndImporte1GreaterThan(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Byte pagado, Byte baja, Byte compensada, BigDecimal zero);

	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndPagadoAndBaja(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Byte pagado, Byte baja);

	Optional<ChequeraCuotaEntity> findByChequeraCuotaId(Long chequeraCuotaId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<ChequeraCuotaEntity> findWithLockByChequeraCuotaId(Long chequeraCuotaId);

	List<ChequeraCuotaPoliticaProjection> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdInAndAlternativaId(
			Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds, Integer alternativaId);

	/**
	 * Cuotas legacy con {@code chequeraId} nulo. Las corrige el job de backfill para no
	 * escribir durante una lectura.
	 */
	Page<ChequeraCuotaEntity> findAllByChequeraIdIsNull(Pageable pageable);

	Optional<ChequeraCuotaEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId,
			Integer cuotaId);

	Optional<ChequeraCuotaEntity> findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndPagadoAndImporte1GreaterThanAndVencimiento1LessThanOrderByVencimiento1Desc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Byte baja, Byte pagado, BigDecimal importe1, OffsetDateTime vencimiento1);

	Optional<ChequeraCuotaEntity> findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndCuotaIdOrderByProductoIdDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId, Integer cuotaId);

	void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
			Long chequeraSerieId);

	@Query("SELECT new um.tesoreria.core.model.internal.CuotaPeriodoDto(cc.mes, cc.anho, COUNT(*)) " +
		   "FROM ChequeraCuotaEntity cc " +
		   "JOIN ChequeraSerieEntity cs ON cc.chequeraId = cs.chequeraId " +
		   "WHERE cs.lectivoId = :lectivoId " +
		   "AND cc.importe1 > 0 " +
		   "GROUP BY cc.mes, cc.anho " +
		   "ORDER BY cc.anho, cc.mes")
	List<CuotaPeriodoDto> findCuotaPeriodosByLectivoId(@Param("lectivoId") Integer lectivoId);

	@Query("SELECT c FROM ChequeraCuotaEntity c LEFT JOIN FETCH c.producto WHERE c.chequeraId IN :chequeraIds")
	List<ChequeraCuotaEntity> findAllByChequeraIdIn(@Param("chequeraIds") List<Long> chequeraIds);

	@Query("SELECT c FROM ChequeraCuotaEntity c LEFT JOIN FETCH c.producto WHERE c.facultadId = :facultadId AND c.tipoChequeraId = :tipoChequeraId AND c.chequeraSerieId IN :chequeraSerieIds")
	List<ChequeraCuotaEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn(@Param("facultadId") Integer facultadId, @Param("tipoChequeraId") Integer tipoChequeraId, @Param("chequeraSerieIds") List<Long> chequeraSerieIds);

}
