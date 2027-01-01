/**
 * 
 */
package um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.dependencias.geografica.application.service.GeograficaService;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.GeograficaLectivo;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping({"/geografica", "/api/tesoreria/core/geografica"})
@RequiredArgsConstructor
public class GeograficaController {

	private final GeograficaService service;

	@RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
	@GetMapping("/")
	public ResponseEntity<List<Geografica>> findAll() {
        return ResponseEntity.ok(service.findAll());
	}

	@RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
	@GetMapping("/sede/{geograficaId}")
	public ResponseEntity<List<Geografica>> findAllBySede(@PathVariable Integer geograficaId) {
        return ResponseEntity.ok(service.findAllBySede(geograficaId));
	}

	@RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
	@GetMapping("/lectivo/{lectivoId}")
	public ResponseEntity<List<GeograficaLectivo>> findAllByLectivoId(@PathVariable Integer lectivoId) {
        return ResponseEntity.ok(service.findAllByLectivoId(lectivoId));
	}

	@RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
	@GetMapping("/{geograficaId}")
	public ResponseEntity<Geografica> findByGeograficaId(@PathVariable Integer geograficaId) {
        return service.findByGeograficaId(geograficaId)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Geografica no encontrada"));
	}

}
