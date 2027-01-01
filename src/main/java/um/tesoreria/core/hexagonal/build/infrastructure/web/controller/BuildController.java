package um.tesoreria.core.hexagonal.build.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.build.application.service.BuildService;
import um.tesoreria.core.hexagonal.build.domain.model.Build;
import um.tesoreria.core.hexagonal.build.infrastructure.web.dto.BuildResponse;
import um.tesoreria.core.hexagonal.build.infrastructure.web.mapper.BuildDtoMapper;

@RestController
@RequestMapping({"/build", "/api/tesoreria/core/build"})
@RequiredArgsConstructor
public class BuildController {

    private final BuildService service;
    private final BuildDtoMapper dtoMapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/last")
    public ResponseEntity<BuildResponse> findLast() {
        return ResponseEntity.ok(dtoMapper.toResponse(service.findLast()));
    }

    @RequierePermiso(value = "sistema.catalogos.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<BuildResponse> add() {
        return ResponseEntity.ok(dtoMapper.toResponse(service.add(new Build())));
    }
}
