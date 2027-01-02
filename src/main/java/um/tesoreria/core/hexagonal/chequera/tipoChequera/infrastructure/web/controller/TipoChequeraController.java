package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.exception.TipoChequeraException;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service.TipoChequeraService;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.dto.TipoChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.dto.TipoChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.dto.TipoChequeraSearchResponse;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.web.mapper.TipoChequeraDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/tipoChequera", "/api/tesoreria/core/tipoChequera"})
@RequiredArgsConstructor
public class TipoChequeraController {

    private final TipoChequeraService service;
    private final TipoChequeraDtoMapper tipoChequeraDtoMapper;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<TipoChequeraResponse>> findAll() {
        List<TipoChequeraResponse> responses = service.findAll().stream()
                .map(tipoChequeraDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/search")
    public ResponseEntity<List<TipoChequeraSearchResponse>> findAllByStrings(@RequestBody List<String> conditions) {
        List<TipoChequeraSearchResponse> responses = service.findAllByStrings(conditions).stream()
                .map(tipoChequeraDtoMapper::toSearchResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/search/{geograficaId}")
    public ResponseEntity<List<TipoChequeraSearchResponse>> findAllByStringsAndGeograficaId(
            @RequestBody List<String> conditions, @PathVariable Integer geograficaId) {
        List<TipoChequeraSearchResponse> responses = service.findAllByStringsAndGeograficaId(conditions, geograficaId).stream()
                .map(tipoChequeraDtoMapper::toSearchResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/asignable/{facultadId}/{lectivoId}/{geograficaId}/{claseChequeraId}")
    public ResponseEntity<List<TipoChequeraResponse>> findAllAsignable(@PathVariable Integer facultadId,
                                                                       @PathVariable Integer lectivoId,
                                                                       @PathVariable Integer geograficaId,
                                                                       @PathVariable Integer claseChequeraId) {
        List<TipoChequeraResponse> responses = service.findAllAsignable(facultadId, lectivoId, geograficaId, claseChequeraId)
                .stream().map(tipoChequeraDtoMapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/facultad/{facultadId}/geografica/{geograficaId}")
    public ResponseEntity<List<TipoChequeraResponse>> findAllByFacultadIdAndGeograficaId(@PathVariable Integer facultadId,
                                                                                         @PathVariable Integer geograficaId) {
        List<TipoChequeraResponse> responses = service.findAllByFacultadIdAndGeograficaId(facultadId, geograficaId)
                .stream().map(tipoChequeraDtoMapper::toResponse).collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/{tipoChequeraId}")
    public ResponseEntity<TipoChequeraResponse> findByTipoChequeraId(@PathVariable Integer tipoChequeraId) {
        try {
            TipoChequera domain = service.findByTipoChequeraId(tipoChequeraId);
            return ResponseEntity.ok(tipoChequeraDtoMapper.toResponse(domain));
        } catch (TipoChequeraException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/last")
    public ResponseEntity<TipoChequeraResponse> findLast() {
        try {
            TipoChequera domain = service.findLast();
            return ResponseEntity.ok(tipoChequeraDtoMapper.toResponse(domain));
        } catch (TipoChequeraException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<TipoChequeraResponse> add(@RequestBody TipoChequeraRequest request) {
        TipoChequera domain = tipoChequeraDtoMapper.toDomain(request);
        TipoChequera created = service.add(domain);
        return ResponseEntity.ok(tipoChequeraDtoMapper.toResponse(created));
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PutMapping("/{tipochequeraId}")
    public ResponseEntity<TipoChequeraResponse> update(@RequestBody TipoChequeraRequest request,
                                                       @PathVariable Integer tipochequeraId) {
        TipoChequera domain = tipoChequeraDtoMapper.toDomain(request);
        TipoChequera updated = service.update(domain, tipochequeraId);
        return ResponseEntity.ok(tipoChequeraDtoMapper.toResponse(updated));
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @DeleteMapping("/{tipochequeraId}")
    public ResponseEntity<Void> delete(@PathVariable Integer tipochequeraId) {
        service.delete(tipochequeraId);
        return ResponseEntity.noContent().build();
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/unmark")
    public ResponseEntity<Void> unmark() {
        service.unmark();
        return ResponseEntity.noContent().build();
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/mark/{tipochequeraId}/{imprimir}")
    public ResponseEntity<Void> mark(@PathVariable Integer tipochequeraId, @PathVariable Byte imprimir) {
        service.mark(tipochequeraId, imprimir);
        return ResponseEntity.noContent().build();
    }

}
