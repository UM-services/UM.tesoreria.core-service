/**
 * 
 */
package um.tesoreria.core.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.kotlin.model.ChequeraAlternativa;

/**
 * @author daniel
 *
 */
@Repository
public interface ChequeraAlternativaRepository extends JpaRepository<ChequeraAlternativa, Long> {

	public List<ChequeraAlternativa> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);

	public List<ChequeraAlternativa> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

	public Optional<ChequeraAlternativa> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaId(
			Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId,
			Integer alternativaId);

	public void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(Integer facultadId, Integer tipoChequeraId,
			Long chequeraSerieId);

}
