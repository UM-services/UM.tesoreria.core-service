/**
 * 
 */
package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;

/**
 * @author daniel
 *
 */
public interface JpaChequeraSerieRepository extends JpaRepository<ChequeraSerieEntity, Long>, JpaChequeraSerieRepositoryCustom {

	List<ChequeraSerieEntity> findAllByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId, Sort sort);

	List<ChequeraSeriePoliticaProjection> findPoliticaByPersonaIdAndDocumentoIdOrderByLectivoIdDesc(
			BigDecimal personaId, Integer documentoId);

	List<ChequeraSerieEntity> findAllByFacultadIdAndChequeraSerieId(Integer facultadId, Long chequeraSerieId,
	                                                                Sort sort);

	List<ChequeraSerieEntity> findAllByPersonaIdAndDocumentoIdAndLectivoIdAndFacultadId(BigDecimal personaId,
	                                                                                    Integer documentoId, Integer lectivoId, Integer facultadId);

	List<ChequeraSerieEntity> findAllByLectivoIdAndFacultadId(Integer lectivoId, Integer facultadId);

	boolean existsByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndPersonaIdIsNotNullAndDocumentoIdIsNotNull(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    List<ChequeraSerieEntity> findAllByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId, Integer lectivoId, Integer geograficaId);

    List<ChequeraSerieEntity> findAllByLectivoIdAndFacultadIdAndPersonaId(Integer lectivoId, Integer facultadId, BigDecimal bigDecimal);

    List<ChequeraSerieEntity> findAllByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId, Integer facultadId,
                                                                             Integer geograficaId);

    List<ChequeraSerieDeudorProjection> findDeudoresByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId,
                                                                                           Integer facultadId,
                                                                                           Integer geograficaId);

    List<ChequeraSerieReporteProjection> findReporteByLectivoIdAndGeograficaId(Integer lectivoId,
                                                                               Integer geograficaId);

    List<ChequeraSerieReporteProjection> findReporteByLectivoId(Integer lectivoId);

	List<ChequeraSerieEntity> findAllByGeograficaIdAndFacultadIdInAndLectivoIdIn(Integer geograficaId,
	                                                                             List<Integer> facultadIds, List<Integer> lectivoIds);

	List<ChequeraSerieEntity> findAllByFacultadIdAndLectivoIdAndTipoChequeraId(Integer facultadId, Integer lectivoId,
	                                                                           Integer tipoChequeraId);

	List<ChequeraSerieEntity> findAllByPersonaIdAndDocumentoIdAndFacultadId(BigDecimal personaId, Integer documentoId,
	                                                                        Integer facultadId);

	List<ChequeraSerieEntity> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId);

	List<ChequeraSerieEntity> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc(
			BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId);

	List<ChequeraSerieEntity> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaIdIn(Integer facultadId,
	                                                                                       Integer lectivoId, Integer geograficaId, List<BigDecimal> personaIds);

	List<ChequeraSerieEntity> findAllByPersonaIdAndDocumentoIdAndLectivoId(BigDecimal personaId, Integer documentoId, Integer lectivoId);

	Optional<ChequeraSerieEntity> findFirstByFacultadIdAndPersonaIdAndDocumentoIdAndLectivoId(Integer facultadId,
	                                                                                          BigDecimal personaId, Integer documentoId, Integer lectivoId);

	Optional<ChequeraSerieEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId,
	                                                                                  Integer tipoChequeraId, Long chequeraSerieId);

	Optional<ChequeraSerieEntity> findByChequeraId(Long chequeraId);

	Optional<ChequeraSerieEntity> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaId(
			BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId);

	Optional<ChequeraSerieEntity> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraId(
			BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId,
			Integer tipoChequeraId);

	Optional<ChequeraSerieEntity> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdAndGeograficaIdAndTipoChequeraIdIn(
			BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId, Integer geograficaId,
			List<Integer> tipoChequeraIds);

	Optional<ChequeraSerieEntity> findFirstByPersonaIdAndDocumentoIdAndFacultadIdAndTipoChequeraIdIn(
			BigDecimal personaId, Integer documentoId, Integer facultadId, List<Integer> tipoChequeraIds, Sort sort);

	List<ChequeraSerieEntity> findAllByPersonaIdAndDocumentoIdAndFacultadIdAndTipoChequeraIdIn(
			BigDecimal personaId, Integer documentoId, Integer facultadId, List<Integer> tipoChequeraIds, Sort sort);

	void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
	                                                              Long chequeraSerieId);

    List<ChequeraSerieLectivoProjection> findAllByFacultadIdInAndTipoChequeraIdInAndChequeraSerieIdIn(
            Collection<Integer> facultadIds, Collection<Integer> tipoChequeraIds, Collection<Long> chequeraSerieIds);
}
