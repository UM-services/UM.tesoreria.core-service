package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.controller;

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
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.application.service.PoliticaArancelariaPersonaCompletaService;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaContexto;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.in.PoliticaArancelariaMasivaUseCase;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaDetallePageResponse;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaDetalleRequest;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaJobResponse;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaMasivaRequest;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaPersonaRequest;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.dto.PoliticaArancelariaPersonaResponse;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.web.mapper.PoliticaArancelariaMasivaDtoMapper;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Endpoints de la P.A. automática: documento puntual y corrida masiva. */
@RestController
@RequestMapping("/api/tesoreria/core/politicaArancelaria")
@RequiredArgsConstructor
public class PoliticaArancelariaMasivaController {

    private final PoliticaArancelariaMasivaUseCase masivaUseCase;
    private final PoliticaArancelariaMasivaDtoMapper mapper;
    private final Clock clock;
    private final PoliticaArancelariaPersonaCompletaService personaCompletaService;

    @PostMapping("/persona/{personaId}")
    @RequierePermiso(value = "chequeras.politica.ejecutar", permitirServicio = true)
    public ResponseEntity<PoliticaArancelariaPersonaResponse> aplicarPersona(
            @PathVariable BigDecimal personaId,
            @RequestBody(required = false) PoliticaArancelariaPersonaRequest request) {
        boolean dryRun = request != null && Boolean.TRUE.equals(request.dryRun());
        Integer documentoId = request == null ? null : request.documentoId();
        PoliticaArancelariaContexto contexto = PoliticaArancelariaContexto.manual(
                LocalDate.now(clock), masivaUseCase.lectivoCorriente(), dryRun);
        return ResponseEntity.ok(mapper.toResponse(
                personaCompletaService.procesar(personaId, documentoId, contexto)));
    }

    @PostMapping("/masiva")
    @RequierePermiso(value = "chequeras.politica.ejecutar", permitirServicio = true)
    public ResponseEntity<PoliticaArancelariaJobResponse> iniciar(
            @RequestBody(required = false) PoliticaArancelariaMasivaRequest request,
            HttpServletRequest http) {
        var job = masivaUseCase.iniciar(mapper.toFiltro(request), usuarioId(http), usuarioLogin(http));
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mapper.toResponse(job));
    }

    @GetMapping("/masiva/{jobId}")
    @RequierePermiso(value = "chequeras.politica.consultar", permitirServicio = true)
    public ResponseEntity<PoliticaArancelariaJobResponse> consultar(@PathVariable Long jobId) {
        return ResponseEntity.ok(mapper.toResponse(masivaUseCase.consultar(jobId)));
    }

    @PostMapping("/masiva/{jobId}/detalle")
    @RequierePermiso(value = "chequeras.politica.consultar", permitirServicio = true)
    public ResponseEntity<PoliticaArancelariaDetallePageResponse> detalle(
            @PathVariable Long jobId,
            @RequestBody(required = false) PoliticaArancelariaDetalleRequest request) {
        return ResponseEntity.ok(mapper.toResponse(
                masivaUseCase.detalle(jobId, mapper.toFiltro(request))));
    }

    @PostMapping("/masiva/{jobId}/cancelar")
    @RequierePermiso(value = "chequeras.politica.ejecutar", permitirServicio = true)
    public ResponseEntity<PoliticaArancelariaJobResponse> cancelar(@PathVariable Long jobId) {
        return ResponseEntity.ok(mapper.toResponse(masivaUseCase.cancelar(jobId)));
    }

    @GetMapping("/masiva/pendientes")
    @RequierePermiso(value = "chequeras.politica.consultar", permitirServicio = true)
    public ResponseEntity<List<PoliticaArancelariaJobResponse>> pendientes() {
        return ResponseEntity.ok(masivaUseCase.pendientes().stream()
                .map(mapper::toResponse).toList());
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

    private String usuarioLogin(HttpServletRequest request) {
        String login = request.getHeader("X-User-Login");
        return login == null || login.isBlank() ? null : login.trim();
    }
}
