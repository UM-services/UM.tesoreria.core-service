package um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.academico.cargoMateria.application.service.CargoMateriaService;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.dto.CargoMateriaResponse;
import um.tesoreria.core.hexagonal.academico.cargoMateria.infrastructure.web.mapper.CargoMateriaDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/cargomateria", "/api/tesoreria/core/cargomateria"})
@RequiredArgsConstructor
public class CargoMateriaController {

    private final CargoMateriaService service;
    private final CargoMateriaDtoMapper dtoMapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<CargoMateriaResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }
}
