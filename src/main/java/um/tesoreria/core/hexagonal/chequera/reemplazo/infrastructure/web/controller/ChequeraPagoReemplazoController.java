package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.service.ChequeraPagoReemplazoService;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;

@RestController
@RequestMapping({"/chequerapagoreemplazo", "/api/tesoreria/core/chequerapagoreemplazo"})
@RequiredArgsConstructor
public class ChequeraPagoReemplazoController {

    private final ChequeraPagoReemplazoService service;

    @RequierePermiso(value = "chequeras.reemplazo.consultar", permitirServicio = true)
    @GetMapping("/{chequeraPagoReemplazoId}")
    public ResponseEntity<ChequeraPagoReemplazo> findByChequeraPagoReemplazoId(
            @PathVariable Long chequeraPagoReemplazoId) {
        return ResponseEntity.ok(service.findByChequeraPagoReemplazoId(chequeraPagoReemplazoId));
    }
}
