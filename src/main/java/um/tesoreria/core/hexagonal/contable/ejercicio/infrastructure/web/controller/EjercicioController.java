/**
 * 
 */
package um.tesoreria.core.hexagonal.contable.ejercicio.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.time.OffsetDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
import um.tesoreria.core.hexagonal.contable.ejercicio.application.exception.EjercicioNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.ejercicio.application.service.EjercicioService;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.EjercicioFechas;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.CreateEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.DeleteEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in.UpdateEjercicioUseCase;
import um.tesoreria.core.hexagonal.contable.ejercicio.infrastructure.web.dto.EjercicioRequest;
import um.tesoreria.core.hexagonal.contable.ejercicio.infrastructure.web.dto.EjercicioResponse;
import um.tesoreria.core.hexagonal.contable.ejercicio.infrastructure.web.mapper.EjercicioDtoMapper;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping({"/ejercicio", "/api/tesoreria/core/ejercicio"})
@RequiredArgsConstructor
public class EjercicioController {
	
	private final EjercicioService service;
	private final CreateEjercicioUseCase createUseCase;
	private final UpdateEjercicioUseCase updateUseCase;
	private final DeleteEjercicioUseCase deleteUseCase;
	private final EjercicioDtoMapper dtoMapper;

	@RequierePermiso(value = "contable.consultar", permitirServicio = true)
	@GetMapping("/")
	public ResponseEntity<List<EjercicioResponse>> findAll() {
		return ResponseEntity.ok(service.findAll().stream().map(dtoMapper::toResponse).toList());
	}
	
	@RequierePermiso(value = "contable.consultar", permitirServicio = true)
	@GetMapping("/{ejercicioId}")
	public ResponseEntity<EjercicioResponse> findByEjercicioId(@PathVariable Integer ejercicioId) {
		try {
			return ResponseEntity.ok(dtoMapper.toResponse(service.findByEjercicioId(ejercicioId)));
		} catch (EjercicioNoEncontradoException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
		}
	}
	
	@RequierePermiso(value = "contable.consultar", permitirServicio = true)
	@GetMapping("/last")
	public ResponseEntity<EjercicioResponse> findLast() {
		return ResponseEntity.ok(dtoMapper.toResponse(service.findLast()));
	}
	
	@RequierePermiso(value = "contable.consultar", permitirServicio = true)
	@GetMapping("/fecha/{fecha}")
	public ResponseEntity<EjercicioResponse> findByFecha(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fecha) {
		try {
			return ResponseEntity.ok(dtoMapper.toResponse(service.getByFecha(EjercicioFechas.aDia(fecha))));
		} catch (EjercicioNoEncontradoException e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
		}
	}
	
	// Escrituras: fachada del slice contable/ejercicio; sus errores los responde EjercicioExceptionAdvice.
	@RequierePermiso(value = "contable.administrar", permitirServicio = true)
	@PostMapping("/")
	public ResponseEntity<EjercicioResponse> add(@RequestBody EjercicioRequest request) {
		return ResponseEntity.ok(dtoMapper.toResponse(createUseCase.createEjercicio(dtoMapper.toDomain(request))));
	}
	
	@RequierePermiso(value = "contable.administrar", permitirServicio = true)
	@PutMapping("/{ejercicioId}")
	public ResponseEntity<EjercicioResponse> update(@RequestBody EjercicioRequest request, @PathVariable Integer ejercicioId) {
		return ResponseEntity.ok(dtoMapper.toResponse(
				updateUseCase.updateEjercicio(ejercicioId, dtoMapper.toDomain(request))));
	}
	
	@RequierePermiso(value = "contable.administrar", permitirServicio = true)
	@DeleteMapping("/{ejercicioId}")
	public ResponseEntity<Void> delete(@PathVariable Integer ejercicioId) {
		deleteUseCase.deleteEjercicio(ejercicioId);
		return ResponseEntity.noContent().build();
	}

}
