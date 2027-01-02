package um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.application.service.FacultadPagoCuentaService;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.web.dto.FacultadPagoCuentaResponse;
import um.tesoreria.core.hexagonal.dependencias.facultadPagoCuenta.infrastructure.web.mapper.FacultadPagoCuentaDtoMapper;

@RestController
@RequestMapping({"/facultadpagocuenta", "/api/tesoreria/core/facultadpagocuenta"})
@RequiredArgsConstructor
public class FacultadPagoCuentaController {

    private final FacultadPagoCuentaService service;
    private final FacultadPagoCuentaDtoMapper mapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{tipoPagoId}")
    public ResponseEntity<FacultadPagoCuentaResponse> findByUnique(@PathVariable Integer facultadId,
                                                                   @PathVariable Integer tipoPagoId) {
        return ResponseEntity.ok(mapper.toResponse(service.findByUnique(facultadId, tipoPagoId)));
    }
}
