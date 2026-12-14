/**
 * 
 */
package um.tesoreria.core.hexagonal.chequera.baja.application.service;

import tools.jackson.databind.DeserializationFeature;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import jakarta.transaction.Transactional;

import java.util.List;

import org.springframework.stereotype.Service;

import um.tesoreria.core.hexagonal.chequera.baja.application.exception.BajaException;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.DatosBaja;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.entity.BajaEntity;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.repository.BajaReporteProjection;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.persistence.repository.JpaBajaRepository;
import lombok.extern.slf4j.Slf4j;

/**
 * @author daniel
 *
 */
@Service
@Slf4j
public class BajaService {

	private final JpaBajaRepository repository;

	public BajaService(JpaBajaRepository repository) {
		this.repository = repository;
	}

	public List<BajaEntity> findAllByChequeraIdIn(List<Long> chequeraIds) {
		return repository.findAllByChequeraIdIn(chequeraIds);
	}

	public List<BajaEntity> findAllByLectivoAndGeografica(Integer lectivoId, Integer geograficaId) {
		return repository.findAllByLectivoIdAndChequeraSerieGeograficaId(lectivoId, geograficaId);
	}

	public List<BajaReporteProjection> findReporteByLectivoAndGeografica(Integer lectivoId, Integer geograficaId) {
		return repository.findReporteByLectivoIdAndChequeraSerieGeograficaId(lectivoId, geograficaId);
	}

	public BajaEntity findByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
		log.debug("Processing BajaService.findByUnique");
		return repository
				.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId)
				.map(baja -> {
					logBaja(baja);
                    return baja;
				})
				.orElseThrow(() -> new BajaException(facultadId, tipoChequeraId, chequeraSerieId));
	}

	public java.util.Optional<DatosBaja> findDatosByUnique(Integer facultadId, Integer tipoChequeraId,
														   Long chequeraSerieId) {
		return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId,
						chequeraSerieId)
				.map(baja -> new DatosBaja(baja.getFacultadId(), baja.getTipoChequeraId(),
						baja.getChequeraSerieId(), baja.getLectivoId(), baja.getPersonaId(),
						baja.getDocumentoId(), baja.getFecha(), baja.getObservaciones()));
	}

	public BajaEntity add(BajaEntity baja) {
		log.debug("Processing add");
		baja = repository.save(baja);
		logBaja(baja);
		return baja;
	}

	public BajaEntity update(BajaEntity newBaja, Long bajaId) {
		log.debug("Processing update");
		return repository.findByBajaId(bajaId).map(baja -> {
			baja = new BajaEntity(newBaja.getBajaId(), newBaja.getFacultadId(), newBaja.getTipoChequeraId(),
					newBaja.getChequeraSerieId(), newBaja.getChequeraId(), newBaja.getLectivoId(),
					newBaja.getPersonaId(), newBaja.getDocumentoId(), newBaja.getFecha(), newBaja.getObservaciones(),
					newBaja.getEgresado(), null, null, null, null, null);
			baja = repository.save(baja);
			logBaja(baja);
			return baja;
		}).orElseThrow(() -> new BajaException(bajaId));
	}

	@Transactional
	public void deleteByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
		log.debug("Processing deleteByUnique");
		repository.deleteByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
	}

	private void logBaja(BajaEntity baja) {
		try {
			log.debug("Baja -> {}", JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(baja));
		} catch (JacksonException e) {
			log.debug("Baja log error -> {}", e.getMessage());
		}
	}

}
