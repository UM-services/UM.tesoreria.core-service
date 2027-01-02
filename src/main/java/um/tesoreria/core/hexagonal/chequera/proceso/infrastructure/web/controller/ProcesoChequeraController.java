package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.ports.in.ProcesoChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto.ProcesoDetalleResponse;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto.ProcesoRequest;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.dto.ProcesoResponse;
import um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.web.mapper.ProcesoDtoMapper;

import java.util.List;

/**
 * Proceso encadenado «emitir borradores y enviar» por facultad y sede.
 *
 * <p>Crea un proceso por cada par facultad + sede y lo avanza asíncronamente:
 * EMISIÓN → EXTENDER_DÉBITOS → MAILING. Los pares distintos corren en paralelo; el mismo par
 * queda bloqueado hasta terminar.</p>
 */
@RestController
@RequestMapping({"/proceso/chequera", "/api/tesoreria/core/proceso/chequera"})
@RequiredArgsConstructor
public class ProcesoChequeraController {

    private final ProcesoChequeraUseCase useCase;
    private final ProcesoDtoMapper mapper;

    @PostMapping("/procesos")
    @RequierePermiso(value = "chequeras.proceso.ejecutar", permitirServicio = true)
    public ResponseEntity<List<ProcesoResponse>> iniciar(@RequestBody ProcesoRequest request,
                                                         HttpServletRequest http) {
        List<ProcesoResponse> procesos = useCase.iniciar(mapper.toFiltro(request), usuarioId(http))
                .stream().map(mapper::toResponse).toList();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(procesos);
    }

    @GetMapping("/procesos/pendientes")
    @RequierePermiso(value = "chequeras.proceso.consultar", permitirServicio = true)
    public ResponseEntity<List<ProcesoResponse>> pendientes() {
        return ResponseEntity.ok(useCase.pendientes().stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/procesos/lectivo/{lectivoId}")
    @RequierePermiso(value = "chequeras.proceso.consultar", permitirServicio = true)
    public ResponseEntity<List<ProcesoResponse>> historial(@PathVariable Integer lectivoId) {
        return ResponseEntity.ok(useCase.historial(lectivoId).stream().map(mapper::toResponse).toList());
    }

    @GetMapping("/procesos/{procesoId}")
    @RequierePermiso(value = "chequeras.proceso.consultar", permitirServicio = true)
    public ResponseEntity<ProcesoDetalleResponse> consultar(@PathVariable Long procesoId) {
        return ResponseEntity.ok(mapper.toResponse(useCase.consultar(procesoId)));
    }

    @PostMapping("/procesos/{procesoId}/cancelar")
    @RequierePermiso(value = "chequeras.proceso.ejecutar", permitirServicio = true)
    public ResponseEntity<ProcesoResponse> cancelar(@PathVariable Long procesoId) {
        return ResponseEntity.ok(mapper.toResponse(useCase.cancelar(procesoId)));
    }

    @PostMapping("/procesos/{procesoId}/reanudar")
    @RequierePermiso(value = "chequeras.proceso.ejecutar", permitirServicio = true)
    public ResponseEntity<ProcesoResponse> reanudar(@PathVariable Long procesoId, HttpServletRequest http) {
        return ResponseEntity.ok(mapper.toResponse(useCase.reanudar(procesoId, usuarioId(http))));
    }

    private Long usuarioId(HttpServletRequest request) {
        String header = request.getHeader(RequierePermisoInterceptor.USER_ID_HEADER);
        if (header == null || header.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(header.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
