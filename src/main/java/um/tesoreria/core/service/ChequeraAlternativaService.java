/**
 * 
 */
package um.tesoreria.core.service;

import lombok.RequiredArgsConstructor;
import java.util.List;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import um.tesoreria.core.exception.ChequeraAlternativaException;
import um.tesoreria.core.kotlin.model.ChequeraAlternativa;
import um.tesoreria.core.repository.ChequeraAlternativaRepository;

/**
 * @author daniel
 *
 */
@Service
@RequiredArgsConstructor
public class ChequeraAlternativaService {

	private final ChequeraAlternativaRepository repository;

	public List<ChequeraAlternativa> findAllByChequera(Integer facultadId, Integer tipochequeraId, Long chequeraserieId,
													   Integer alternativaId) {
		return repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(facultadId,
				tipochequeraId, chequeraserieId, alternativaId);
	}

	public List<ChequeraAlternativa> findAllByChequera(Integer facultadId, Integer tipochequeraId,
													   Long chequeraserieId) {
		return repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipochequeraId,
				chequeraserieId);
	}

	public ChequeraAlternativa findByUnique(Integer facultadId, Integer tipochequeraId, Long chequeraserieId,
			Integer productoId, Integer alternativaId) {
		return repository
				.findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaId(facultadId,
						tipochequeraId, chequeraserieId, productoId, alternativaId)
				.orElseThrow(() -> new ChequeraAlternativaException(facultadId, tipochequeraId, chequeraserieId,
						productoId, alternativaId));
	}

	@Transactional
	public List<ChequeraAlternativa> saveAll(List<ChequeraAlternativa> chequeraAlternativas) {
		chequeraAlternativas = repository.saveAll(chequeraAlternativas);
		return chequeraAlternativas;
	}

	@Transactional
	public void deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId(Integer facultadId, Integer tipochequeraId,
			Long chequeraserieId) {
		repository.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipochequeraId,
				chequeraserieId);
	}

}
