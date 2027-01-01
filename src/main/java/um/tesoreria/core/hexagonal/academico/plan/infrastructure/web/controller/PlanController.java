package um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.academico.plan.application.service.PlanService;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.dto.PlanResponse;
import um.tesoreria.core.hexagonal.academico.plan.infrastructure.web.mapper.PlanDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/plan", "/api/tesoreria/core/plan"})
@RequiredArgsConstructor
public class PlanController {

    private final PlanService service;
    private final PlanDtoMapper dtoMapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<PlanResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping({"/facultad/{facultadId}", "/{facultadId}"})
    public ResponseEntity<List<PlanResponse>> findAllByFacultad(@PathVariable Integer facultadId) {
        return ResponseEntity.ok(service.findAllByFacultadId(facultadId).stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{planId}")
    public ResponseEntity<PlanResponse> findByUnique(@PathVariable Integer facultadId, @PathVariable Integer planId) {
        return ResponseEntity.ok(dtoMapper.toResponse(service.findByFacultadIdAndPlanId(facultadId, planId)));
    }
}
