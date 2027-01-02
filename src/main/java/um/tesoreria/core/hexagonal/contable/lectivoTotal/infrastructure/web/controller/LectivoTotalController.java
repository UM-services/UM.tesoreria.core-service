package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.application.exception.LectivoTotalException;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in.LectivoTotalUseCase;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.dto.LectivoTotalResponse;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.mapper.LectivoTotalDtoMapper;

import java.util.List;

@RestController
@RequestMapping({"/lectivototal", "/api/tesoreria/core/lectivototal"})
@RequiredArgsConstructor
public class LectivoTotalController {

    private final LectivoTotalUseCase service;
    private final LectivoTotalDtoMapper mapper;

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/tipo/{facultadId}/{lectivoId}/{tipoChequeraId}")
    public ResponseEntity<List<LectivoTotalResponse>> findAllByTipo(@PathVariable Integer facultadId,
                                                                   @PathVariable Integer lectivoId,
                                                                   @PathVariable Integer tipoChequeraId) {
        return ResponseEntity.ok(service.findAllByTipo(facultadId, lectivoId, tipoChequeraId).stream()
                .map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contable.consultar", permitirServicio = true)
    @GetMapping("/producto/{facultadId}/{lectivoId}/{tipoChequeraId}/{productoId}")
    public ResponseEntity<LectivoTotalResponse> findByProducto(@PathVariable Integer facultadId,
                                                               @PathVariable Integer lectivoId,
                                                               @PathVariable Integer tipoChequeraId,
                                                               @PathVariable Integer productoId) {
        try {
            return ResponseEntity.ok(mapper.toResponse(
                    service.findByProducto(facultadId, lectivoId, tipoChequeraId, productoId)));
        } catch (LectivoTotalException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

}
