package um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.compras.costoParameter.application.service.CostoParameterService;
import um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.web.dto.CostoParameterResponse;
import um.tesoreria.core.hexagonal.compras.costoParameter.infrastructure.web.mapper.CostoParameterDtoMapper;

@RestController
@RequestMapping({"/costoParameter", "/api/tesoreria/core/costoParameter"})
@RequiredArgsConstructor
public class CostoParameterController {

    private final CostoParameterService service;
    private final CostoParameterDtoMapper mapper;

    @RequierePermiso(value = "compras.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<CostoParameterResponse> findParameters() {
        return ResponseEntity.ok(mapper.toResponse(service.findParameters()));
    }
}
