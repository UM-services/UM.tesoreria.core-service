/**
 * 
 */
package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import um.tesoreria.core.hexagonal.contratos.contrato.application.service.ContratadoPersonaQueryService;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratadoPersona;

/**
 * @author daniel
 *
 */
@RestController
@RequestMapping({"/contratadopersona", "/api/tesoreria/core/contratadopersona"})
@RequiredArgsConstructor
public class ContratadoPersonaController {

	private final ContratadoPersonaQueryService service;

	@GetMapping("/")
	public ResponseEntity<List<ContratadoPersona>> findAll() {
		return ResponseEntity.ok(service.findAll());
	}
}
