package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.ports.in.ConsultarAuditoriaEnvioUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.AuditoriaEnvioRequest;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.AuditoriaEnvioResponse;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.ReenvioChequeraRequest;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.dto.ReenvioChequeraResponse;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.web.mapper.AuditoriaEnvioDtoMapper;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.ReenviarChequeraUseCase;

import java.util.List;

/**
 * Auditoría de envíos de las chequeras de un documento.
 *
 * <p>Combina el ledger de envío, los jobs, las confirmaciones del sender y las copias de
 * impresión. La consulta y el reenvío tienen permisos distintos: ver no habilita a enviar. La sede
 * la acota {@link SedeAccessValidator}.</p>
 */
@RestController
@RequestMapping({"/envio/chequera/auditoria", "/api/tesoreria/core/envio/chequera/auditoria"})
@RequiredArgsConstructor
@Slf4j
public class AuditoriaEnvioController {

    private final ConsultarAuditoriaEnvioUseCase consultarUseCase;
    private final ReenviarChequeraUseCase reenviarUseCase;
    private final AuditoriaEnvioDtoMapper mapper;
    private final SedeAccessValidator sedeAccessValidator;

    @PostMapping
    @RequierePermiso(value = "chequeras.auditoria.consultar", permitirServicio = true)
    public ResponseEntity<List<AuditoriaEnvioResponse>> consultar(
            @RequestBody AuditoriaEnvioRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        Integer geograficaId = sedeAccessValidator.resolverGeografica(userId,
                request == null ? null : request.geograficaId());
        log.debug("\n\nProcessing AuditoriaEnvioController.consultar persona={} sede={}\n\n",
                request == null ? null : request.personaId(), geograficaId);
        return ResponseEntity.ok(consultarUseCase.consultar(mapper.toFiltro(request, geograficaId)).stream()
                .map(mapper::toResponse).toList());
    }

    @PostMapping("/reenviar")
    @RequierePermiso(value = "chequeras.envio.ejecutar", permitirServicio = true)
    public ResponseEntity<ReenvioChequeraResponse> reenviar(
            @RequestBody ReenvioChequeraRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        log.debug("\n\nProcessing AuditoriaEnvioController.reenviar {}\n\n",
                request == null ? null : request.chequeraId());
        var solicitud = reenviarUseCase.reenviar(request == null ? null : request.chequeraId(),
                request == null ? null : request.copiaInformes(), false, userId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mapper.toResponse(
                solicitud.getSolicitudId(),
                solicitud.getChequeraId(),
                solicitud.getEstado() == null ? null : solicitud.getEstado().name(),
                solicitud.getIntentos(),
                solicitud.getEnviadoAt()));
    }

}
