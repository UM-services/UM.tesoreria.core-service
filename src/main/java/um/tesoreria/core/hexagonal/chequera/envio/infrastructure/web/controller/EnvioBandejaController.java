package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.ConsultarBandejaEnvioUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioPaginaResponse;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioRequest;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.BandejaEnvioResumenResponse;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.mapper.BandejaEnvioDtoMapper;

import java.util.List;

/**
 * Bandeja de control de envíos: chequeras enviadas y pendientes por lectivo, facultad y sede.
 *
 * <p>La sede efectiva la resuelve {@link SedeAccessValidator}: un operador de sede sólo ve la
 * suya, aunque pida otra (o todas). El detalle se pagina en el servidor.</p>
 */
@RestController
@RequestMapping({"/envio/chequera/bandeja", "/api/tesoreria/core/envio/chequera/bandeja"})
@RequiredArgsConstructor
@Slf4j
public class EnvioBandejaController {

    private final ConsultarBandejaEnvioUseCase useCase;
    private final BandejaEnvioDtoMapper mapper;
    private final SedeAccessValidator sedeAccessValidator;

    @PostMapping("/resumen")
    @RequierePermiso(value = "chequeras.envio.consultar", permitirServicio = true)
    public ResponseEntity<List<BandejaEnvioResumenResponse>> resumen(
            @RequestBody BandejaEnvioRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        Integer geograficaId = sedeAccessValidator.resolverGeografica(userId, request.geograficaId());
        log.debug("\n\nProcessing EnvioBandejaController.resumen lectivo={} facultad={} sede={}\n\n",
                request.lectivoId(), request.facultadId(), geograficaId);
        return ResponseEntity.ok(useCase.resumen(request.lectivoId(), request.facultadId(), geograficaId)
                .stream().map(mapper::toResponse).toList());
    }

    @PostMapping("/items")
    @RequierePermiso(value = "chequeras.envio.consultar", permitirServicio = true)
    public ResponseEntity<BandejaEnvioPaginaResponse> items(
            @RequestBody BandejaEnvioRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        Integer geograficaId = sedeAccessValidator.resolverGeografica(userId, request.geograficaId());
        var filtro = mapper.toFiltro(request);
        filtro.setGeograficaId(geograficaId);
        return ResponseEntity.ok(mapper.toResponse(useCase.items(filtro)));
    }
}
