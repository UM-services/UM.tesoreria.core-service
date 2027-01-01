package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.exception.ChequeraMessageCheckException;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.application.service.ChequeraMessageCheckService;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;

import java.util.UUID;

@RestController
@RequestMapping({"/chequeraMessageCheck", "/api/tesoreria/core/chequeraMessageCheck"})
public class ChequeraMessageCheckController {

    private final ChequeraMessageCheckService service;

    public ChequeraMessageCheckController(ChequeraMessageCheckService service) {
        this.service = service;
    }

    @RequierePermiso(value = "chequeras.envio.consultar", permitirServicio = true)
    @GetMapping("/{chequeraMessageCheckId}")
    public ResponseEntity<ChequeraMessageCheck> findByChequeraMessageCheckId(
            @PathVariable UUID chequeraMessageCheckId) {
        try {
            return ResponseEntity.ok(service.findByChequeraMessageCheckId(chequeraMessageCheckId));
        } catch (ChequeraMessageCheckException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.envio.ejecutar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<ChequeraMessageCheck> add(@RequestBody ChequeraMessageCheck chequeraMessageCheck) {
        return ResponseEntity.ok(service.add(chequeraMessageCheck));
    }
}
