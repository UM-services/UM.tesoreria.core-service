package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.exception.TipoChequeraSedeException;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.TipoChequeraSedeUseCase;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping({"/tipochequerasede", "/api/tesoreria/core/tipochequerasede"})
@RequiredArgsConstructor
public class TipoChequeraSedeController {

    private final TipoChequeraSedeUseCase service;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<TipoChequeraSede>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/sede/{geograficaId}/{modulo}")
    public ResponseEntity<List<TipoChequeraSede>> findAllByGeograficaId(@PathVariable Integer geograficaId,
                                                                        @PathVariable String modulo) {
        return ResponseEntity.ok(service.findAllByGeograficaId(geograficaId, modulo));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/lectivo/{lectivoId}/{facultadId}/{geograficaId}/{modulo}")
    public ResponseEntity<List<TipoChequeraSede>> findAllByGeograficaId(@PathVariable Integer lectivoId,
                                                                        @PathVariable Integer facultadId,
                                                                        @PathVariable Integer geograficaId,
                                                                        @PathVariable String modulo) {
        return ResponseEntity.ok(service.findAllByLectivoIdAndFacultadId(lectivoId, facultadId, geograficaId,
                modulo));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/persona/{personaId}/{documentoId}/{lectivoId}/{facultadId}")
    public ResponseEntity<List<TipoChequeraSede>> findAllByPersonaId(@PathVariable BigDecimal personaId,
                                                                     @PathVariable Integer documentoId,
                                                                     @PathVariable Integer lectivoId,
                                                                     @PathVariable Integer facultadId) {
        return ResponseEntity.ok(service.findAllByPersonaId(personaId, documentoId, lectivoId, facultadId));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/tablero/{lectivoId}/{geograficaId}")
    public ResponseEntity<List<TipoChequeraSede>> findAllByLectivoIdAndGeograficaId(@PathVariable Integer lectivoId,
                                                                                    @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(service.findAllByLectivoIdAndGeograficaId(lectivoId, geograficaId));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/{tipoChequeraId}")
    public ResponseEntity<TipoChequeraSede> findByTipoChequeraId(@PathVariable Integer tipoChequeraId) {
        try {
            return ResponseEntity.ok(service.findByTipoChequeraId(tipoChequeraId));
        } catch (TipoChequeraSedeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
