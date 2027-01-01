package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.controller;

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
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.in.ReenviarChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.EnvioReenvioRequest;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.dto.EnvioSolicitudResponse;
import um.tesoreria.core.hexagonal.chequera.envio.infrastructure.web.mapper.EnvioSolicitudDtoMapper;

/**
 * Reenvío manual de una chequera, aunque el ledger la tenga como {@code ENVIADO}.
 *
 * <p>Es el único camino que puede destrabar una solicitud ya enviada: reactiva el ledger y vuelve
 * a publicar. Lo usan la pantalla de auditoría de envíos y el botón de envío de la emisión
 * individual; el envío masivo sigue usando el job y no pasa por acá.</p>
 */
@RestController
@RequestMapping({"/envio/chequera/reenvio", "/api/tesoreria/core/envio/chequera/reenvio"})
@RequiredArgsConstructor
@Slf4j
public class EnvioReenvioController {

    private final ReenviarChequeraUseCase useCase;
    private final EnvioSolicitudDtoMapper mapper;

    @PostMapping
    @RequierePermiso(value = "chequeras.envio.ejecutar", permitirServicio = true)
    public ResponseEntity<EnvioSolicitudResponse> reenviar(
            @RequestBody EnvioReenvioRequest request,
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long userId) {
        log.debug("\n\nProcessing EnvioReenvioController.reenviar {}\n\n",
                request == null ? null : request.chequeraId());
        var solicitud = useCase.reenviar(request == null ? null : request.chequeraId(),
                request == null ? null : request.copiaInformes(),
                request == null ? null : request.codigoBarras(), userId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(mapper.toResponse(solicitud));
    }

}
