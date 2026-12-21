/**
 * 
 */
package um.tesoreria.core.hexagonal.dependencias.geografica.application.service;

import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaLectivoByLectivoUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficasBySedeUseCase;

/**
 * @author daniel
 *
 */
@Service
@RequiredArgsConstructor
public class GeograficaService {

	private final GetAllGeograficasUseCase getAllGeograficasUseCase;
	private final GetGeograficasBySedeUseCase getGeograficasBySedeUseCase;
	private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
	private final GetGeograficaLectivoByLectivoUseCase getGeograficaLectivoByLectivoUseCase;

	public List<Geografica> findAll() {
		return getAllGeograficasUseCase.getAllGeograficas();
	}

	public List<Geografica> findAllBySede(Integer geograficaId) {
		if (geograficaId == 0) {
			return getAllGeograficasUseCase.getAllGeograficas();
		}
		return getGeograficasBySedeUseCase.getGeograficasBySede(geograficaId);
	}

	public List<GeograficaLectivo> findAllByLectivoId(Integer lectivoId) {
		return getGeograficaLectivoByLectivoUseCase.getByLectivoId(lectivoId);
	}

	public Optional<Geografica> findByGeograficaId(Integer geograficaId) {
		return getGeograficaByIdUseCase.getGeograficaById(geograficaId);
	}

}
