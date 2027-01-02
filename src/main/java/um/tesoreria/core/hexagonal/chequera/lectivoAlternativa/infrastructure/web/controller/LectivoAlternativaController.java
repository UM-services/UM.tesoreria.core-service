package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.exception.LectivoAlternativaException;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.service.LectivoAlternativaService;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.dto.LectivoAlternativaResponse;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.mapper.LectivoAlternativaDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/tesoreria/core/lectivoAlternativa")
@RequiredArgsConstructor
public class LectivoAlternativaController {

    private final LectivoAlternativaService service;
    private final LectivoAlternativaDtoMapper dtoMapper;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/tipo/{facultadId}/{lectivoId}/{tipoChequeraId}/{alternativaId}")
    public ResponseEntity<List<LectivoAlternativaResponse>> findAllByTipo(
            @PathVariable Integer facultadId,
            @PathVariable Integer lectivoId,
            @PathVariable Integer tipoChequeraId,
            @PathVariable Integer alternativaId) {
        return ResponseEntity.ok(service.findAllByTipo(facultadId, lectivoId, tipoChequeraId, alternativaId)
                .stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{lectivoId}/{tipoChequeraId}/{productoId}/{alternativaId}")
    public ResponseEntity<LectivoAlternativaResponse> findByFacultadIdAndLectivoIdAndTipochequeraIdAndProductoIdAndAlternativaId(
            @PathVariable Integer facultadId,
            @PathVariable Integer lectivoId,
            @PathVariable Integer tipoChequeraId,
            @PathVariable Integer productoId,
            @PathVariable Integer alternativaId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service
                    .findByFacultadIdAndLectivoIdAndTipochequeraIdAndProductoIdAndAlternativaId(
                            facultadId, lectivoId, tipoChequeraId, productoId, alternativaId)));
        } catch (LectivoAlternativaException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }
}
