package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.TipoChequeraLectivoSedeUseCase;

import java.util.List;

@RestController
@RequestMapping({"/tipochequeralectivosede", "/api/tesoreria/core/tipochequeralectivosede"})
@RequiredArgsConstructor
public class TipoChequeraLectivoSedeController {

    private final TipoChequeraLectivoSedeUseCase service;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/disenho/{facultadId}/{lectivoId}/{geograficaId}")
    public ResponseEntity<List<TipoChequeraLectivoSede>> findAllByDisenho(@PathVariable Integer facultadId,
                                                                          @PathVariable Integer lectivoId,
                                                                          @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(service.findAllByDisenho(facultadId, lectivoId, geograficaId));
    }
}
