package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.application.exception.CarreraChequeraException;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.application.service.CarreraChequeraService;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.dto.CarreraChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.dto.CarreraChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.web.mapper.CarreraChequeraDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/carrerachequera", "/api/tesoreria/core/carrerachequera"})
@RequiredArgsConstructor
public class CarreraChequeraController {

    private final CarreraChequeraService service;
    private final CarreraChequeraDtoMapper dtoMapper;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/curso/{facultadId}/{lectivoId}/{geograficaId}/{claseChequeraId}/{curso}")
    public ResponseEntity<List<CarreraChequeraResponse>> findAllByCurso(@PathVariable Integer facultadId,
            @PathVariable Integer lectivoId, @PathVariable Integer geograficaId, @PathVariable Integer claseChequeraId,
            @PathVariable Integer curso) {
        return ResponseEntity.ok(service.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndClaseChequeraIdAndCurso(
                facultadId, lectivoId, geograficaId, claseChequeraId, curso)
                .stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/unique/{facultadId}/{lectivoId}/{planId}/{carreraId}/{claseChequeraId}/{curso}/{geograficaId}")
    public ResponseEntity<CarreraChequeraResponse> findByUnique(@PathVariable Integer facultadId,
            @PathVariable Integer lectivoId, @PathVariable Integer planId, @PathVariable Integer carreraId,
            @PathVariable Integer claseChequeraId, @PathVariable Integer curso, @PathVariable Integer geograficaId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.findByUnique(facultadId, lectivoId, planId, carreraId,
                    claseChequeraId, curso, geograficaId)));
        } catch (CarreraChequeraException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<CarreraChequeraResponse> add(@RequestBody CarreraChequeraRequest request) {
        return ResponseEntity.ok(dtoMapper.toResponse(service.add(dtoMapper.toDomain(request))));
    }

    @RequierePermiso(value = "chequeras.administrar", permitirServicio = true)
    @PutMapping("/{carrerachequeraId}")
    public ResponseEntity<CarreraChequeraResponse> update(@RequestBody CarreraChequeraRequest request, @PathVariable Long carrerachequeraId) {
        return ResponseEntity.ok(dtoMapper.toResponse(service.update(dtoMapper.toDomain(request), carrerachequeraId)));
    }
}
