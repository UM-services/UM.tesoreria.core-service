package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service.TipoChequeraFacultadLectivoGeograficaCantidadQueryService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;

import java.util.List;

@RestController
@RequestMapping({"/tipoChequeraFacultadLectivoGeografica", "/api/tesoreria/core/tipoChequeraFacultadLectivoGeografica"})
@RequiredArgsConstructor
public class TipoChequeraFacultadLectivoGeograficaCantidadController {

    private final TipoChequeraFacultadLectivoGeograficaCantidadQueryService service;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/sede/{facultadId}/{lectivoId}/{geograficaId}")
    public ResponseEntity<List<TipoChequeraFacultadLectivoGeograficaCantidad>> findAllBySede(@PathVariable Integer facultadId, @PathVariable Integer lectivoId, @PathVariable Integer geograficaId) {
        return ResponseEntity.ok(service.findAllBySede(facultadId, lectivoId, geograficaId));
    }

}
