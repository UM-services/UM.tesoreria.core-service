package um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.academico.curso.application.exception.CursoException;
import um.tesoreria.core.hexagonal.academico.curso.application.service.CursoService;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.dto.CursoResponse;
import um.tesoreria.core.hexagonal.academico.curso.infrastructure.web.mapper.CursoDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/curso", "/api/tesoreria/core/curso"})
@RequiredArgsConstructor
public class CursoController {

    private final CursoService service;
    private final CursoDtoMapper dtoMapper;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<CursoResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream().map(dtoMapper::toResponse).collect(Collectors.toList()));
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/{cursoId}")
    public ResponseEntity<CursoResponse> findByCursoId(@PathVariable Integer cursoId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.findByCursoId(cursoId)));
        } catch (CursoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/top/{claseChequeraId}")
    public ResponseEntity<CursoResponse> findTopByClaseChequeraId(@PathVariable Integer claseChequeraId) {
        try {
            return ResponseEntity.ok(dtoMapper.toResponse(service.findTopByClaseChequera(claseChequeraId)));
        } catch (CursoException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }
}
