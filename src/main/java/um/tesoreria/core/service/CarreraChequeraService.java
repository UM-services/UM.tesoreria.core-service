/**
 * 
 */
package um.tesoreria.core.service;

import tools.jackson.databind.DeserializationFeature;

import lombok.RequiredArgsConstructor;
import java.util.List;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import um.tesoreria.core.exception.CarreraChequeraException;
import um.tesoreria.core.kotlin.model.CarreraChequera;
import um.tesoreria.core.repository.CarreraChequeraRepository;

/**
 * @author daniel
 *
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CarreraChequeraService {

	private final CarreraChequeraRepository repository;

	public List<CarreraChequera> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(Integer facultadId,
																										  Integer lectivoId, Integer geograficaId, Integer claseChequeraId, Integer curso) {
		return repository.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(facultadId,
				lectivoId, geograficaId, claseChequeraId, curso);
	}

	public CarreraChequera findByUnique(Integer facultadId, Integer lectivoId, Integer planId, Integer carreraId,
			Integer claseChequeraId, Integer curso, Integer geograficaId) {
		var carreraChequera = repository
				.findByFacultadIdAndLectivoIdAndPlanIdAndCarreraIdAndClaseChequeraIdAndCursoAndGeograficaId(facultadId, lectivoId, planId,
						carreraId, claseChequeraId, curso, geograficaId)
				.orElseThrow(() -> new CarreraChequeraException(facultadId, lectivoId, planId, carreraId, curso,
						geograficaId));
        try {
            log.debug("CarreraChequera found: {}", JsonMapper.builder().disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).findAndAddModules().build().writerWithDefaultPrettyPrinter().writeValueAsString(carreraChequera));
        } catch (JacksonException e) {
            log.debug("CarreraChequera error: {}", e.getMessage());
        }
        return carreraChequera;
	}

	public CarreraChequera add(CarreraChequera carreraChequera) {
		return repository.save(carreraChequera);
	}

	public CarreraChequera update(CarreraChequera newCarreraChequera, Long carreraChequeraId) {
		return repository.findByCarreraChequeraId(carreraChequeraId).map(carreraChequera -> {
			carreraChequera = new CarreraChequera(carreraChequeraId, newCarreraChequera.getFacultadId(),
					newCarreraChequera.getLectivoId(), newCarreraChequera.getPlanId(),
					newCarreraChequera.getCarreraId(), newCarreraChequera.getClaseChequeraId(),
					newCarreraChequera.getCurso(), newCarreraChequera.getGeograficaId(),
					newCarreraChequera.getTipoChequeraId());
			return repository.save(carreraChequera);
		}).orElseThrow(() -> new CarreraChequeraException(carreraChequeraId));
	}

}
