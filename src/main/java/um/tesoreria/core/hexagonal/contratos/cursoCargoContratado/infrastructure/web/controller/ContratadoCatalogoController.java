package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception.CatalogoNoDisponibleException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service.ContratadoCatalogoService;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CargoTipoContratadoResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.dto.CursoContratadoResponse;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.web.mapper.ContratadoCatalogoDtoMapper;

/**
 * Catálogos de cursos y tipos de cargo para la asignación de contratados.
 *
 * <p>El navegador de Tesorería no llama a Haberes: lee estos endpoints y el core resuelve el
 * catálogo del otro servicio. Si el catálogo no está disponible se responde 503 (nunca 401/403)
 * para no confundir al frontend con una sesión vencida.
 */
@RestController
@RequestMapping("/api/tesoreria/core/contratado/catalogo")
@RequiredArgsConstructor
public class ContratadoCatalogoController {

    private final ContratadoCatalogoService service;
    private final ContratadoCatalogoDtoMapper dtoMapper;

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/cargotipo")
    public ResponseEntity<List<CargoTipoContratadoResponse>> cargos() {
        List<CargoTipoContratadoResponse> cargos = service.cargos().stream()
                .map(dtoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(cargos);
    }

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/curso/{facultadId}/{geograficaId}")
    public ResponseEntity<List<CursoContratadoResponse>> cursos(@PathVariable Integer facultadId,
            @PathVariable Integer geograficaId) {
        List<CursoContratadoResponse> cursos = service.cursos(facultadId, geograficaId).stream()
                .map(dtoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(cursos);
    }

    @RequierePermiso(value = "contratados.administrar", permitirServicio = true)
    @PostMapping("/curso/{facultadId}/{geograficaId}/buscar")
    public ResponseEntity<List<CursoContratadoResponse>> buscarCursos(@PathVariable Integer facultadId,
            @PathVariable Integer geograficaId, @RequestBody(required = false) List<String> condiciones) {
        List<CursoContratadoResponse> cursos = service.buscarCursos(facultadId, geograficaId, condiciones)
                .stream()
                .map(dtoMapper::toResponse)
                .toList();
        return ResponseEntity.ok(cursos);
    }

    @ExceptionHandler(CatalogoNoDisponibleException.class)
    public ResponseEntity<Map<String, String>> catalogoNoDisponible(CatalogoNoDisponibleException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("detail", exception.getMessage()));
    }

}
