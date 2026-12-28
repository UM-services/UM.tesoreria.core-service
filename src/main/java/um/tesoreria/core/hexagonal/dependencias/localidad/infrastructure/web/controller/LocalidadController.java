package um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.dependencias.localidad.application.exception.LocalidadException;
import um.tesoreria.core.hexagonal.dependencias.localidad.application.service.LocalidadService;
import um.tesoreria.core.hexagonal.dependencias.localidad.domain.model.Localidad;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.dto.LocalidadRequest;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.dto.LocalidadResponse;
import um.tesoreria.core.hexagonal.dependencias.localidad.infrastructure.web.mapper.LocalidadDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/localidad", "/api/tesoreria/core/localidad"})
@RequiredArgsConstructor
public class LocalidadController {

    private final LocalidadService service;
    private final LocalidadDtoMapper mapper;

    @PostMapping("/")
    public ResponseEntity<LocalidadResponse> add(@RequestBody LocalidadRequest request) {
        Localidad localidad = mapper.toDomain(request);
        return ResponseEntity.ok(mapper.toResponse(service.add(localidad)));
    }

    @GetMapping("/provincia/{facultadId}/{provinciaId}")
    public ResponseEntity<List<LocalidadResponse>> findAllByProvinciaId(@PathVariable Integer facultadId,
                                                                        @PathVariable Integer provinciaId) {
        return ResponseEntity.ok(service.findAllByProvinciaId(facultadId, provinciaId).stream()
                .map(mapper::toResponse).toList());
    }

    @PostMapping("/nombre")
    public ResponseEntity<LocalidadResponse> findByNombre(@RequestBody LocalidadRequest request) {
        Localidad localidad = mapper.toDomain(request);
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByNombre(
                    localidad.getFacultadId(), localidad.getProvinciaId(), localidad.getNombre())));
        } catch (LocalidadException e) {
            throw new ResponseStatusException(HttpStatus.OK, e.getMessage());
        }
    }

    @GetMapping("/unique/{facultadId}/{provinciaId}/{localidadId}")
    public ResponseEntity<LocalidadResponse> findByUnique(@PathVariable Integer facultadId,
                                                          @PathVariable Integer provinciaId,
                                                          @PathVariable Integer localidadId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(
                    service.findByUnique(facultadId, provinciaId, localidadId)));
        } catch (LocalidadException e) {
            throw new ResponseStatusException(HttpStatus.OK, e.getMessage());
        }
    }

    @GetMapping("/last/{facultadId}/{provinciaId}")
    public ResponseEntity<LocalidadResponse> findLast(@PathVariable Integer facultadId,
                                                      @PathVariable Integer provinciaId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findLast(facultadId, provinciaId)));
        } catch (LocalidadException e) {
            throw new ResponseStatusException(HttpStatus.OK, e.getMessage());
        }
    }
}
