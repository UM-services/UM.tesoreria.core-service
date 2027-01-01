package um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.exception.ArancelPorcentajeException;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.application.service.ArancelPorcentajeService;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.domain.model.ArancelPorcentaje;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.infrastructure.web.dto.ArancelPorcentajeRequest;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.infrastructure.web.dto.ArancelPorcentajeResponse;
import um.tesoreria.core.hexagonal.chequera.arancelPorcentaje.infrastructure.web.mapper.ArancelPorcentajeDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/arancelporcentaje", "/api/tesoreria/core/arancelporcentaje"})
@RequiredArgsConstructor
public class ArancelPorcentajeController {

    private final ArancelPorcentajeService service;
    private final ArancelPorcentajeDtoMapper dtoMapper;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/aranceltipo/{aranceltipoId}")
    public ResponseEntity<List<ArancelPorcentajeResponse>> findAllByArancelTipoId(@PathVariable Integer aranceltipoId) {
        List<ArancelPorcentajeResponse> responses = service.findAllByArancelTipoId(aranceltipoId).stream()
                .map(dtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/unique/{aranceltipoId}/{productoId}")
    public ResponseEntity<ArancelPorcentajeResponse> findByUnique(@PathVariable Integer aranceltipoId,
                                                                   @PathVariable Integer productoId) {
        try {
            ArancelPorcentaje domain = service.findByUnique(aranceltipoId, productoId);
            return ResponseEntity.ok(dtoMapper.toResponse(domain));
        } catch (ArancelPorcentajeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<ArancelPorcentajeResponse> add(@RequestBody ArancelPorcentajeRequest request) {
        ArancelPorcentaje domain = dtoMapper.toDomain(request);
        ArancelPorcentaje created = service.add(domain);
        return ResponseEntity.ok(dtoMapper.toResponse(created));
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PutMapping("/{arancelporcentajeId}")
    public ResponseEntity<ArancelPorcentajeResponse> update(@RequestBody ArancelPorcentajeRequest request,
                                                             @PathVariable Long arancelporcentajeId) {
        ArancelPorcentaje domain = dtoMapper.toDomain(request);
        ArancelPorcentaje updated = service.update(domain, arancelporcentajeId);
        return ResponseEntity.ok(dtoMapper.toResponse(updated));
    }
}
