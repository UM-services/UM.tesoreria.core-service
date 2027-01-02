package um.tesoreria.core.hexagonal.cobranza.importacionPago.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.application.service.ClickPagosLineaParser;
import um.tesoreria.core.hexagonal.cobranza.importacionPago.domain.model.ClickPagosLinea;

@RestController
@RequestMapping({"/clickPagos", "/api/tesoreria/core/clickPagos"})
@RequiredArgsConstructor
public class ClickPagosController {

    private final ClickPagosLineaParser service;

    @RequierePermiso(value = "chequeras.cobranzas.importar", permitirServicio = true)
    @PostMapping("/processLine/{verify}")
    public ResponseEntity<ClickPagosLinea> processLine(@RequestBody String line, @PathVariable Boolean verify) {
        return ResponseEntity.ok(service.processLine(line, verify));
    }
}
