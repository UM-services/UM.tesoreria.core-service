/**
 *
 */
package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.in.GetAllCargosByPersonaUseCase;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoRegistroResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoRequest;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoCargoContratadoResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service.CursoCargoContratadoService;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper.CursoCargoContratadoDtoMapper;

/**
 * @author daniel
 */
@RestController
@RequestMapping({"/cursocargocontratado", "/api/core/cursocargocontratado", "/api/tesoreria/core/cursocargocontratado"})
@Slf4j
@RequiredArgsConstructor
public class CursoCargoContratadoController {

    private final CursoCargoContratadoService service;
    private final GetAllCargosByPersonaUseCase getAllCargosByPersonaUseCase;
    private final CursoCargoContratadoDtoMapper cursoCargoContratadoDtoMapper;

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/cursos/contrato/{contratoId}/periodo/{anho}/{mes}/persona/{personaId}/{documentoId}")
    public ResponseEntity<List<CursoCargoContratadoResponse>> findAllByContrato(@PathVariable Long contratoId,
                                                                                @PathVariable Integer anho,
                                                                                @PathVariable Integer mes,
                                                                                @PathVariable BigDecimal personaId,
                                                                                @PathVariable Integer documentoId
    ) {
        List<CursoCargoContratadoResponse> productResponses = getAllCargosByPersonaUseCase
                .getAllCargosByPersona(contratoId, anho, mes, personaId, documentoId)
                .stream()
                .map(cursoCargoContratadoDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(productResponses);
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/cursos/persona/{personaId}/{documentoId}/periodo/{anho}/{mes}")
    public ResponseEntity<List<CursoCargoContratadoRegistroResponse>> findAllByPersona(@PathVariable BigDecimal personaId,
                                                                                      @PathVariable Integer documentoId,
                                                                                      @PathVariable Integer anho,
                                                                                      @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByPersona(personaId, documentoId, anho, mes).stream()
                .map(cursoCargoContratadoDtoMapper::toRegistroResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/curso/{cursoId}/{anho}/{mes}")
    public ResponseEntity<List<CursoCargoContratadoRegistroResponse>> findAllByCurso(@PathVariable Long cursoId,
                                                                                    @PathVariable Integer anho,
                                                                                    @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByCurso(cursoId, anho, mes).stream()
                .map(cursoCargoContratadoDtoMapper::toRegistroResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/periodo/{anho}/{mes}")
    public ResponseEntity<List<CursoCargoContratadoRegistroResponse>> findAllByPeriodo(@PathVariable Integer anho,
                                                                                      @PathVariable Integer mes) {
        return ResponseEntity.ok(service.findAllByPeriodo(anho, mes).stream()
                .map(cursoCargoContratadoDtoMapper::toRegistroResponse).toList());
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/{cursocargocontratadoId}")
    public ResponseEntity<CursoCargoContratadoRegistroResponse> findByCursoCargo(@PathVariable Long cursocargocontratadoId) {
        return ResponseEntity.ok(cursoCargoContratadoDtoMapper.toRegistroResponse(
                service.findByCursoCargo(cursocargocontratadoId)));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<CursoCargoContratadoRegistroResponse> add(@RequestBody CursoCargoContratadoRequest cursocargocontratado) {
        return ResponseEntity.ok(cursoCargoContratadoDtoMapper.toRegistroResponse(
                service.add(cursoCargoContratadoDtoMapper.toDomain(cursocargocontratado))));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PutMapping("/{cursoCargoContratadoId}")
    public ResponseEntity<CursoCargoContratadoRegistroResponse> update(@RequestBody CursoCargoContratadoRequest cursoCargoContratadoRequest,
                                                                       @PathVariable Long cursoCargoContratadoId) {
        return ResponseEntity.ok(cursoCargoContratadoDtoMapper.toRegistroResponse(
                service.update(cursoCargoContratadoDtoMapper.toDomain(cursoCargoContratadoRequest),
                        cursoCargoContratadoId)));
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @DeleteMapping("/{cursoCargoContratadoId}")
    public ResponseEntity<Void> delete(@PathVariable Long cursoCargoContratadoId) {
        service.delete(cursoCargoContratadoId);
        return ResponseEntity.noContent().build();
    }

}
