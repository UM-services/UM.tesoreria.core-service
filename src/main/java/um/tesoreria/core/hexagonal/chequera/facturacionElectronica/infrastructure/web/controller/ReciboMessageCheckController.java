package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.controller;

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
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.ReciboMessageCheckException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.ReciboMessageCheckService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboMessageCheck;

import java.util.UUID;

@RestController
@RequestMapping({"/reciboMessageCheck", "/api/tesoreria/core/reciboMessageCheck"})
public class ReciboMessageCheckController {

    private final ReciboMessageCheckService service;

    public ReciboMessageCheckController(ReciboMessageCheckService service) {
        this.service = service;
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    @GetMapping("/{reciboMessageCheckId}")
    public ResponseEntity<ReciboMessageCheck> findByReciboMessageCheckId(
            @PathVariable UUID reciboMessageCheckId) {
        try {
            return ResponseEntity.ok(service.findByReciboMessageCheckId(reciboMessageCheckId));
        } catch (ReciboMessageCheckException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<ReciboMessageCheck> add(@RequestBody ReciboMessageCheck reciboMessageCheck) {
        return ResponseEntity.ok(service.add(reciboMessageCheck));
    }
}
