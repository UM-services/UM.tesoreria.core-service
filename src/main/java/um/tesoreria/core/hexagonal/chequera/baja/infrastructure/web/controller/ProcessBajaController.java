package um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.baja.domain.ports.in.ProcessBajaUseCase;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.dto.BajaProcesoRequest;
import um.tesoreria.core.hexagonal.chequera.baja.infrastructure.web.mapper.BajaProcesoDtoMapper;

@RestController
@RequestMapping({"/processBaja", "/api/tesoreria/core/processBaja"})
@RequiredArgsConstructor
public class ProcessBajaController {

    private final ProcessBajaUseCase service;
    private final BajaProcesoDtoMapper mapper;

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/undo/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    public ResponseEntity<Boolean> undoBaja(@PathVariable Integer facultadId,
                                            @PathVariable Integer tipoChequeraId,
                                            @PathVariable Long chequeraSerieId) {
        return ResponseEntity.ok(service.undoBaja(facultadId, tipoChequeraId, chequeraSerieId));
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/make")
    public ResponseEntity<Boolean> makeBaja(@RequestBody BajaProcesoRequest baja) {
        return ResponseEntity.ok(service.makeBaja(mapper.toDomain(baja)));
    }
}
