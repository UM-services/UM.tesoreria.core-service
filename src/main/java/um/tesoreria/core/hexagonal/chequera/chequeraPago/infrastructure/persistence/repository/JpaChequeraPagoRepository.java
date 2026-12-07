/**
 * 
 */
package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;


/**
 * @author daniel
 *
 */
@Repository
public interface JpaChequeraPagoRepository extends JpaRepository<ChequeraPagoEntity, Long> {

	List<ChequeraPagoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
	                                                                                Integer tipoChequeraId, Long chequeraSerieId);

	List<ChequeraPagoCuotaKeyProjection> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn(
			Integer facultadId, Integer tipoChequeraId, List<Long> chequeraSerieIds);

	boolean existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
	                                                              Long chequeraSerieId);

	List<ChequeraPagoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId);

	List<ChequeraPagoEntity> findAllByFechaGreaterThanEqualAndFechaLessThanAndTipoPagoIdGreaterThan(OffsetDateTime fechaInicio, OffsetDateTime fechaFin, Integer tipoPagoThreshold);

	List<ChequeraPagoEntity> findAllByTipoPagoIdAndAcreditacion(Integer tipoPagoId, OffsetDateTime fechaAcreditacion);

	List<ChequeraPagoEntity> findAllByTipoPagoIdAndFechaGreaterThanEqualAndFechaLessThan(Integer tipoPagoId, OffsetDateTime fechaInicio, OffsetDateTime fechaFin);

    @EntityGraph(attributePaths = {
            "chequeraCuota",
            "chequeraCuota.facultad",
            "chequeraCuota.tipoChequera",
            "chequeraCuota.chequeraSerie",
            "chequeraCuota.chequeraSerie.persona",
            "chequeraCuota.chequeraSerie.domicilio",
            "chequeraCuota.chequeraSerie.lectivo",
            "chequeraCuota.chequeraSerie.geografica",
            "tipoPago"
    })
    List<ChequeraPagoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoId(Integer facultadId, Integer tipoChequeraId, Integer lectivoId);

    @EntityGraph(attributePaths = {
            "chequeraCuota",
            "chequeraCuota.facultad",
            "chequeraCuota.tipoChequera",
            "chequeraCuota.chequeraSerie",
            "chequeraCuota.chequeraSerie.persona",
            "chequeraCuota.chequeraSerie.domicilio",
            "chequeraCuota.chequeraSerie.lectivo",
            "chequeraCuota.chequeraSerie.geografica",
            "tipoPago"
    })
    List<ChequeraPagoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoIdAndChequeraCuotaChequeraSerieGeograficaId(
            Integer facultadId, Integer tipoChequeraId, Integer lectivoId, Integer geograficaId);

	Optional<ChequeraPagoEntity> findByChequeraPagoId(Long chequeraPagoId);

	Optional<ChequeraPagoEntity> findByIdMercadoPago(String idMercadoPago);

	Optional<ChequeraPagoEntity> findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdOrderByOrdenDesc(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId);

	List<ChequeraPagoEntity> findAllByArchivo(String archivo);

	void deleteAllByArchivo(String archivo);

	void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
			Long chequeraSerieId);

}
