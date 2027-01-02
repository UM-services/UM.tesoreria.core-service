package um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.personas.domicilio.application.exception.DomicilioException;
import um.tesoreria.core.hexagonal.personas.domicilio.application.service.DomicilioService;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.dto.DomicilioRequest;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.dto.DomicilioResponse;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.mapper.DomicilioDtoMapper;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.dto.DomicilioKeyResponse;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.web.mapper.DomicilioKeyDtoMapper;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping({"/domicilio", "/api/tesoreria/core/domicilio"})
@RequiredArgsConstructor
@Slf4j
public class DomicilioController {

    private final DomicilioService domicilioService;
    private final DomicilioDtoMapper domicilioDtoMapper;
    private final DomicilioKeyDtoMapper domicilioKeyDtoMapper;

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<DomicilioResponse> create(@RequestBody DomicilioRequest request) {
        var domicilio = domicilioDtoMapper.toDomain(request);
        var created = domicilioService.create(domicilio);
        return new ResponseEntity<>(domicilioDtoMapper.toResponse(created), HttpStatus.CREATED);
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/{domicilioId}")
    public ResponseEntity<DomicilioResponse> findById(@PathVariable Long domicilioId) {
        return domicilioService.findById(domicilioId)
                .map(domain -> ResponseEntity.ok(domicilioDtoMapper.toResponse(domain)))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/unique/{personaId}/{documentoId}")
    public ResponseEntity<DomicilioResponse> findByUnique(@PathVariable BigDecimal personaId,
                                                           @PathVariable Integer documentoId) {
        try {
            return ResponseEntity.ok(domicilioDtoMapper.toResponse(domicilioService.findByUnique(personaId, documentoId)));
        } catch (DomicilioException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/pagador/{facultadId}/{personaId}/{documentoId}/{lectivoId}")
    public ResponseEntity<DomicilioResponse> findWithPagador(@PathVariable Integer facultadId,
                                                              @PathVariable BigDecimal personaId,
                                                              @PathVariable Integer documentoId,
                                                              @PathVariable Integer lectivoId) {
        var domain = domicilioService.findWithPagador(facultadId, personaId, documentoId, lectivoId);
        return ResponseEntity.ok(domicilioDtoMapper.toResponse(domain));
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @PostMapping("/unifieds")
    public ResponseEntity<List<DomicilioKeyResponse>> findAllByUnifieds(@RequestBody List<String> unifieds) {
        return ResponseEntity.ok(domicilioService.findAllByUnifieds(unifieds).stream()
                .map(domicilioKeyDtoMapper::toResponse).toList());
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @PutMapping("/{domicilioId}")
    public ResponseEntity<DomicilioResponse> update(@PathVariable Long domicilioId,
                                                     @RequestBody DomicilioRequest request) {
        var domicilio = domicilioDtoMapper.toDomain(request);
        return domicilioService.update(domicilioId, domicilio)
                .map(domain -> ResponseEntity.ok(domicilioDtoMapper.toResponse(domain)))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @RequierePermiso(value = "personas.administrar", permitirServicio = true)
    @PostMapping("/sincronize")
    public ResponseEntity<DomicilioResponse> sincronize(@RequestBody DomicilioRequest request) {
        var domicilio = domicilioDtoMapper.toDomain(request);
        var result = domicilioService.sincronize(domicilio);
        return ResponseEntity.ok(domicilioDtoMapper.toResponse(result));
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/capture/{personaId}/{documentoId}")
    public ResponseEntity<Integer> capture(@PathVariable BigDecimal personaId, @PathVariable Integer documentoId) {
        log.info("CAPTURE[controller] -> inicio personaId={}, documentoId={}", personaId, documentoId);
        var result = domicilioService.capture(personaId, documentoId);
        log.info("CAPTURE[controller] -> resultado={}", result);
        return ResponseEntity.ok(result);
    }
}
