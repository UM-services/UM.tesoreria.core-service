package um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.format.annotation.DateTimeFormat;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.InscripcionFullDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import um.tesoreria.core.hexagonal.personas.persona.application.exception.PersonaException;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaService;
import um.tesoreria.core.hexagonal.personas.persona.application.service.PersonaSugerenciaService;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.Persona;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaExamenResponse;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaRequest;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaResponse;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.PersonaSugerenciaResponse;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.mapper.PersonaDtoMapper;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.web.dto.DeudaPersonaDto;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaKey;

@RestController
@RequestMapping({"/persona", "/api/tesoreria/core/persona"})
@RequiredArgsConstructor
public class PersonaController {

	private final PersonaService service;
	private final PersonaDtoMapper dtoMapper;
	private final PersonaSugerenciaService sugerenciaService;

	@Operation(summary = "Sugerencias de personas con chequeras en facultades del usuario",
			description = "Busca por apellido o nombre en cualquier lectivo. q requiere al menos tres caracteres "
					+ "alfanuméricos; todos los términos deben coincidir, sin distinguir mayúsculas ni tildes. "
					+ "Prioriza apellidos que comienzan con el primer término. limite es 8 por defecto y admite hasta 20. "
					+ "El userId es un filtro y no acredita la identidad del solicitante; el gateway debe vincularlo a la sesión.")
	@ApiResponse(responseCode = "200", description = "Hasta limite sugerencias; sin coincidencias, lista vacía")
	@ApiResponse(responseCode = "400", description = "Búsqueda de menos de tres caracteres útiles o parámetros inválidos")
	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/sugerencias/usuario/{userId}")
	public ResponseEntity<List<PersonaSugerenciaResponse>> sugerenciasPorUsuario(
			@PathVariable Long userId, @RequestParam String q,
			@RequestParam(defaultValue = "8") int limite) {
		try {
			return ResponseEntity.ok(sugerenciaService.findByUsuario(userId, q, limite).stream()
					.map(PersonaSugerenciaResponse::from).toList());
		} catch (IllegalArgumentException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/santander")
	public ResponseEntity<List<PersonaResponse>> findAllSantander() {
		List<PersonaResponse> responses = service.findAllSantander().stream()
				.map(dtoMapper::toResponse)
				.collect(Collectors.toList());
		return ResponseEntity.ok(responses);
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/inscriptossinchequera/{facultadId}/{lectivoId}/{geograficaId}/{curso}")
	public ResponseEntity<List<PersonaKey>> findAllInscriptosSinChequera(@PathVariable Integer facultadId,
			@PathVariable Integer lectivoId, @PathVariable Integer geograficaId, @PathVariable Integer curso) {
		return ResponseEntity.ok(service.findAllInscriptosSinChequera(facultadId, lectivoId, geograficaId, curso));
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/inscriptossinchequeradefault/{facultadId}/{lectivoId}/{geograficaId}/{claseChequeraId}/{curso}")
	public ResponseEntity<List<PersonaKey>> findAllInscriptosSinChequeraDefault(@PathVariable Integer facultadId,
			@PathVariable Integer lectivoId, @PathVariable Integer geograficaId, @PathVariable Integer claseChequeraId,
			@PathVariable Integer curso) {
		return ResponseEntity.ok(service.findAllInscriptosSinChequeraDefault(facultadId, lectivoId, geograficaId, claseChequeraId, curso));
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/preinscriptossinchequera/{facultadId}/{lectivoId}/{geograficaId}")
	public ResponseEntity<List<PersonaKey>> findAllPreInscriptosSinChequera(@PathVariable Integer facultadId,
			@PathVariable Integer lectivoId, @PathVariable Integer geograficaId) {
		return ResponseEntity.ok(service.findAllPreInscriptosSinChequera(facultadId, lectivoId, geograficaId));
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/deudoreslectivo/{facultadId}/{lectivoId}/{geograficaId}/{cuotas}")
	public ResponseEntity<List<PersonaKey>> findAllDeudorByLectivoId(@PathVariable Integer facultadId,
			@PathVariable Integer lectivoId, @PathVariable Integer geograficaId, @PathVariable Integer cuotas) {
		return ResponseEntity.ok(service.findAllDeudorByLectivoId(facultadId, lectivoId, geograficaId, cuotas));
	}

	@RequierePermiso(value = "personas.administrar", permitirServicio = true)
	@PostMapping("/unifieds")
	public ResponseEntity<List<PersonaKey>> findByUnifieds(@RequestBody List<String> unifieds) {
		return ResponseEntity.ok(service.findByUnifieds(unifieds));
	}

	@RequierePermiso(value = "personas.administrar", permitirServicio = true)
	@PostMapping("/search")
	public ResponseEntity<List<PersonaKey>> findByStrings(@RequestBody List<String> conditions) {
		return ResponseEntity.ok(service.findByStrings(conditions));
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/unique/{personaId}/{documentoId}")
	public ResponseEntity<PersonaResponse> findByUnique(@PathVariable BigDecimal personaId, @PathVariable Integer documentoId) {
		try {
			Persona domain = service.findByUnique(personaId, documentoId);
			return ResponseEntity.ok(dtoMapper.toResponse(domain));
		} catch (PersonaException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/bypersonaId/{personaId}")
	public ResponseEntity<PersonaResponse> findByPersonaId(@PathVariable BigDecimal personaId) {
		try {
			Persona domain = service.findByPersonaId(personaId);
			return ResponseEntity.ok(dtoMapper.toResponse(domain));
		} catch (PersonaException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/{uniqueId}")
	public ResponseEntity<PersonaResponse> findByUniqueId(@PathVariable Long uniqueId) {
		try {
			Persona domain = service.findByUniqueId(uniqueId);
			return ResponseEntity.ok(dtoMapper.toResponse(domain));
		} catch (PersonaException e) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
		}
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/deuda/{personaId}/{documentoId}")
	public ResponseEntity<DeudaPersonaDto> deudaByPersona(@PathVariable BigDecimal personaId,
                                                          @PathVariable Integer documentoId) {
		return ResponseEntity.ok(dtoMapper.toDeudaPersonaDto(service.deudaByPersona(personaId, documentoId)));
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/deudaextended/{personaId}/{documentoId}")
	public ResponseEntity<DeudaPersonaDto> deudaByPersonaExtended(@PathVariable BigDecimal personaId,
                                                                  @PathVariable Integer documentoId) {
		return ResponseEntity.ok(dtoMapper.toDeudaPersonaDto(service.deudaByPersonaExtended(personaId, documentoId)));
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/deudaExamen/facultad/{facultadId}/persona/{personaId}/{documentoId}/fecha/{fechaExamen}")
	public ResponseEntity<DeudaExamenResponse> getDeudaExamenByFacultadAndPersona(@PathVariable Integer facultadId, @PathVariable BigDecimal personaId, @PathVariable Integer documentoId, @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime fechaExamen) {
		return ResponseEntity.ok(dtoMapper.toDeudaExamenResponse(service.getDeudaExamenByFacultadAndPersona(facultadId, personaId, documentoId, fechaExamen)));
	}

	@RequierePermiso(value = "personas.administrar", permitirServicio = true)
	@PostMapping("/")
	public ResponseEntity<PersonaResponse> add(@RequestBody PersonaRequest personaRequest) {
		Persona domain = dtoMapper.toDomain(personaRequest);
		Persona created = service.create(domain);
		return ResponseEntity.ok(dtoMapper.toResponse(created));
	}

	@RequierePermiso(value = "personas.administrar", permitirServicio = true)
	@PutMapping("/{uniqueId}")
	public ResponseEntity<PersonaResponse> update(@RequestBody PersonaRequest personaRequest, @PathVariable Long uniqueId) {
		Persona domain = dtoMapper.toDomain(personaRequest);
		Persona updated = service.update(domain, uniqueId);
		return ResponseEntity.ok(dtoMapper.toResponse(updated));
	}

	@RequierePermiso(value = "personas.consultar", permitirServicio = true)
	@GetMapping("/inscripcion/full/{facultadId}/{personaId}/{documentoId}/{lectivoId}")
	public ResponseEntity<InscripcionFullDto> findInscripcionFull(@PathVariable Integer facultadId, @PathVariable BigDecimal personaId, @PathVariable Integer documentoId, @PathVariable Integer lectivoId) {
        try {
            return ResponseEntity.ok(dtoMapper.toInscripcionFullDto(service.findInscripcionFull(facultadId, personaId, documentoId, lectivoId)));
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
	}

}
