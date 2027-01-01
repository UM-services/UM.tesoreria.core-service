package um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.personas.postal.domain.ports.in.PostalUseCase;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.dto.PostalResponse;
import um.tesoreria.core.hexagonal.personas.postal.infrastructure.web.mapper.PostalDtoMapper;

@RestController
@RequestMapping({"/postal", "/api/tesoreria/core/postal"})
@RequiredArgsConstructor
public class PostalController {

    private final PostalUseCase service;
    private final PostalDtoMapper mapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/{codigopostal}")
    public ResponseEntity<PostalResponse> findByCodigopostal(@PathVariable Integer codigopostal) {
        return ResponseEntity.ok(mapper.toResponse(service.findByCodigopostal(codigopostal)));
    }

}
