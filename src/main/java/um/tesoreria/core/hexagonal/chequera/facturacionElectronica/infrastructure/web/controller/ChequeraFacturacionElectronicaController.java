package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.exception.ChequeraFacturacionElectronicaException;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.application.service.DelegacionFacturacionElectronicaService;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.DelegacionFacturacionElectronica;

@RestController
@RequestMapping({"/chequeraFacturacionElectronica", "/api/tesoreria/core/chequeraFacturacionElectronica"})
public class ChequeraFacturacionElectronicaController {

    private final DelegacionFacturacionElectronicaService service;

    public ChequeraFacturacionElectronicaController(DelegacionFacturacionElectronicaService service) {
        this.service = service;
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.consultar", permitirServicio = true)
    @GetMapping("/chequera/{chequeraId}")
    public ResponseEntity<DelegacionFacturacionElectronica> findByChequeraId(@PathVariable Long chequeraId) {
        try {
            return ResponseEntity.ok(service.findByChequeraId(chequeraId));
        } catch (ChequeraFacturacionElectronicaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<DelegacionFacturacionElectronica> add(
            @RequestBody DelegacionFacturacionElectronica chequeraFacturacionElectronica) {
        return ResponseEntity.ok(service.add(chequeraFacturacionElectronica));
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @PutMapping("/{chequeraFacturacionElectronicaId}")
    public ResponseEntity<DelegacionFacturacionElectronica> update(
            @RequestBody DelegacionFacturacionElectronica chequeraFacturacionElectronica,
            @PathVariable Long chequeraFacturacionElectronicaId) {
        return ResponseEntity.ok(service.update(chequeraFacturacionElectronica,
                chequeraFacturacionElectronicaId));
    }

    @RequierePermiso(value = "chequeras.facturacionElectronica.administrar", permitirServicio = true)
    @DeleteMapping("/{chequeraFacturacionElectronicaId}")
    public ResponseEntity<Void> deleteByChequeraFacturacionElectronicaId(
            @PathVariable Long chequeraFacturacionElectronicaId) {
        service.deleteByChequeraFacturacionElectronicaId(chequeraFacturacionElectronicaId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
