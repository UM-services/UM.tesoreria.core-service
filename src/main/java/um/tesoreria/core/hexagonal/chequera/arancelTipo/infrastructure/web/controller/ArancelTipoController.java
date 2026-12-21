/**
 * 
 */
package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.controller;

import java.util.List;
import java.util.stream.Collectors;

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
import um.tesoreria.core.hexagonal.chequera.arancelTipo.application.exception.ArancelTipoException;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoLectivoByLectivoIdUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.dto.ArancelTipoLectivoResponse;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.dto.ArancelTipoRequest;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.dto.ArancelTipoResponse;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.web.mapper.ArancelTipoDtoMapper;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.application.service.ArancelTipoService;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping({"/aranceltipo", "/api/tesoreria/core/aranceltipo"})
@RequiredArgsConstructor
public class ArancelTipoController {

	private final ArancelTipoService service;
	private final GetArancelTipoLectivoByLectivoIdUseCase getArancelTipoLectivoByLectivoIdUseCase;
	private final ArancelTipoDtoMapper arancelTipoDtoMapper;

	@GetMapping("/")
	public ResponseEntity<List<ArancelTipoResponse>> findAll() {
		return ResponseEntity.ok(service.findAll().stream()
				.map(arancelTipoDtoMapper::toResponse).collect(Collectors.toList()));
	}

	@GetMapping("/habilitados")
	public ResponseEntity<List<ArancelTipoResponse>> findAllHabilitados() {
		return ResponseEntity.ok(service.findAllHabilitados().stream()
				.map(arancelTipoDtoMapper::toResponse).collect(Collectors.toList()));
	}

	@GetMapping("/lectivo/{lectivoId}")
	public ResponseEntity<List<ArancelTipoLectivoResponse>> findAllByLectivoId(@PathVariable Integer lectivoId) {
		return ResponseEntity.ok(getArancelTipoLectivoByLectivoIdUseCase.findAllByLectivoId(lectivoId)
				.stream().map(arancelTipoDtoMapper::toResponse).toList());
	}

	@GetMapping("/{arancelTipoId}")
	public ResponseEntity<ArancelTipoResponse> findByArancelTipoId(@PathVariable Integer arancelTipoId) {
		try {
			return ResponseEntity.ok(arancelTipoDtoMapper.toResponse(service.findByArancelTipoId(arancelTipoId)));
		} catch (ArancelTipoException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@GetMapping("/completo/{arancelTipoIdCompleto}")
	public ResponseEntity<ArancelTipoResponse> findByArancelTipoIdCompleto(@PathVariable Integer arancelTipoIdCompleto) {
		try {
			return ResponseEntity.ok(arancelTipoDtoMapper.toResponse(service.findByArancelTipoIdCompleto(arancelTipoIdCompleto)));
		} catch (ArancelTipoException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@GetMapping("/last")
	public ResponseEntity<ArancelTipoResponse> findLast() {
		return ResponseEntity.ok(arancelTipoDtoMapper.toResponse(service.findLast()));
	}

	@PostMapping("/")
	public ResponseEntity<ArancelTipoResponse> add(@RequestBody ArancelTipoRequest arancelTipo) {
		return ResponseEntity.ok(arancelTipoDtoMapper.toResponse(service.add(arancelTipoDtoMapper.toDomain(arancelTipo))));
	}

	@PutMapping("/{arancelTipoId}")
	public ResponseEntity<ArancelTipoResponse> update(@RequestBody ArancelTipoRequest arancelTipo,
	                                                @PathVariable Integer arancelTipoId) {
		return ResponseEntity.ok(arancelTipoDtoMapper.toResponse(service.update(arancelTipoDtoMapper.toDomain(arancelTipo), arancelTipoId)));
	}

	@DeleteMapping("/{arancelTipoId}")
	public ResponseEntity<Void> deleteByAranceltipoId(@PathVariable Integer arancelTipoId) {
		service.deleteByArancelTipoId(arancelTipoId);
		return ResponseEntity.noContent().build();
	}
}
