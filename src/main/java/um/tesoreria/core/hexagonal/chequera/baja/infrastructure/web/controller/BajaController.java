/**
 * 
 */
package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import um.tesoreria.core.hexagonal.chequera.baja.application.exception.BajaException;
import um.tesoreria.core.hexagonal.chequera.baja.application.service.BajaService;
import um.tesoreria.core.hexagonal.chequera.baja.domain.model.ResultadoAnulacionBaja;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.AnularBajaUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.BajaJsonUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.dto.AnulacionBajaResponse;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.dto.BajaRequest;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.mapper.BajaDtoMapper;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping({"/baja", "/api/tesoreria/core/baja"})
@RequiredArgsConstructor
public class BajaController {

	private final BajaService service;
	private final AnularBajaUseCase anularBajaUseCase;
	private final BajaDtoMapper bajaDtoMapper;
	private final BajaJsonUseCase bajaJsonUseCase;

	@RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
	@GetMapping("/unique/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
	public ResponseEntity<Map<String, Object>> findByUnique(@PathVariable Integer facultadId,
	                                                        @PathVariable Integer tipoChequeraId,
	                                                        @PathVariable Long chequeraSerieId) {
		try {
            service.findByUnique(facultadId, tipoChequeraId, chequeraSerieId);
            return ResponseEntity.ok(bajaJsonUseCase.findByUniqueJson(facultadId, tipoChequeraId, chequeraSerieId));
		} catch (BajaException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
	@PostMapping("/")
	public ResponseEntity<Map<String, Object>> add(@RequestBody BajaRequest baja) {
        return ResponseEntity.ok(bajaJsonUseCase.toJson(service.add(bajaDtoMapper.toDomain(baja))));
	}

	@RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
	@PutMapping("/{bajaId}")
	public ResponseEntity<Map<String, Object>> update(@RequestBody BajaRequest baja, @PathVariable Long bajaId) {
        return ResponseEntity.ok(bajaJsonUseCase.toJson(service.update(bajaDtoMapper.toDomain(baja), bajaId)));
	}

	@RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
	@DeleteMapping("/unique/{facultadId}/{tipochequeraId}/{chequeraserieId}")
	public ResponseEntity<Void> deleteByUnique(@PathVariable Integer facultadId, @PathVariable Integer tipochequeraId,
			@PathVariable Long chequeraserieId) {
		service.deleteByUnique(facultadId, tipochequeraId, chequeraserieId);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}

	@RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
	@PostMapping("/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/anulacion")
	public ResponseEntity<AnulacionBajaResponse> anular(@PathVariable Integer facultadId,
													   @PathVariable Integer tipoChequeraId,
													   @PathVariable Long chequeraSerieId) {
		try {
			ResultadoAnulacionBaja resultado = anularBajaUseCase.anular(facultadId, tipoChequeraId, chequeraSerieId);
			return ResponseEntity.ok(new AnulacionBajaResponse(resultado.cuotasActualizadas(),
					resultado.debitosActualizados(), resultado.bajaEliminada()));
		} catch (BajaException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
		}
	}

}
