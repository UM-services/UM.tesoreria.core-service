package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.service.ValorService;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.web.mapper.ValorMovimientoLegacyJsonMapper;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/valor", "/api/tesoreria/core/valor"})
@RequiredArgsConstructor
public class ValorController {

    private final ValorService service;
    private final ValorMovimientoLegacyJsonMapper mapper;

    @RequierePermiso(value = "pagos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<Map<String, Object>>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(mapper::valor).toList());
    }
}
