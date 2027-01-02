package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.CoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto.CoeficienteInflacionRequest;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto.CoeficienteInflacionResponse;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.mapper.CoeficienteInflacionDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/coeficienteinflacion", "/api/tesoreria/core/coeficienteinflacion"})
@RequiredArgsConstructor
public class CoeficienteInflacionController {

    private final CoeficienteInflacionUseCase service;
    private final CoeficienteInflacionDtoMapper mapper;

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<CoeficienteInflacionResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/unique/{anho}/{mes}")
    public ResponseEntity<CoeficienteInflacionResponse> findByUnique(@PathVariable Integer anho,
                                                                     @PathVariable Integer mes) {
        return ResponseEntity.ok(mapper.toResponse(service.findByUnique(anho, mes)));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<CoeficienteInflacionResponse> add(@RequestBody CoeficienteInflacionRequest request) {
        return ResponseEntity.ok(mapper.toResponse(service.add(mapper.toDomain(request))));
    }

    @RequierePermiso(value = "contable.administrar", permitirServicio = true)
    @PutMapping("/{coeficienteinflacionId}")
    public ResponseEntity<CoeficienteInflacionResponse> update(
            @RequestBody CoeficienteInflacionRequest request,
            @PathVariable Long coeficienteinflacionId) {
        return ResponseEntity.ok(mapper.toResponse(
                service.update(mapper.toDomain(request), coeficienteinflacionId)));
    }

}
