package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.application.exception.TipoChequeraMercadoPagoCreditCardException;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.application.service.TipoChequeraMercadoPagoCreditCardService;
import um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.domain.model.TipoChequeraMercadoPagoCreditCard;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/tipoChequeraMercadoPagoCreditCard", "/api/tesoreria/core/tipoChequeraMercadoPagoCreditCard"})
public class TipoChequeraMercadoPagoCreditCardController {

    private final TipoChequeraMercadoPagoCreditCardService service;

    public TipoChequeraMercadoPagoCreditCardController(TipoChequeraMercadoPagoCreditCardService service) {
        this.service = service;
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/activos")
    public ResponseEntity<List<TipoChequeraMercadoPagoCreditCard>> findAllActivos() {
        return ResponseEntity.ok(service.findAllActivos());
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/persist/{tipoChequeraId}/{alternativaId}/{cuotas}")
    public ResponseEntity<String> persist(@PathVariable Integer tipoChequeraId,
                                          @PathVariable Integer alternativaId,
                                          @PathVariable Integer cuotas) {
        return ResponseEntity.ok(service.persist(tipoChequeraId, alternativaId, cuotas));
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @DeleteMapping("/baja/{tipoChequeraId}/{alternativaId}")
    public ResponseEntity<String> baja(@PathVariable Integer tipoChequeraId,
                                       @PathVariable Integer alternativaId) {
        return ResponseEntity.ok(service.baja(tipoChequeraId, alternativaId));
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @DeleteMapping("/baja/id/{id}")
    public ResponseEntity<String> bajaId(@PathVariable UUID id) {
        return ResponseEntity.ok(service.bajaId(id));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/unique/{tipoChequeraId}/{alternativaId}")
    public ResponseEntity<TipoChequeraMercadoPagoCreditCard> findByUnique(
            @PathVariable Integer tipoChequeraId, @PathVariable Integer alternativaId) {
        try {
            return ResponseEntity.ok(service.findByUnique(tipoChequeraId, alternativaId));
        } catch (TipoChequeraMercadoPagoCreditCardException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }
}
