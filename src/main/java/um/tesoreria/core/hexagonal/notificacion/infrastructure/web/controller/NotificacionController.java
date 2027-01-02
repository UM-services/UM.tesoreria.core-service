package um.tesoreria.core.hexagonal.notificacion.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.MailChequeraUseCase;
import um.tesoreria.core.hexagonal.notificacion.domain.ports.in.NotificacionUseCase;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.web.dto.PersonaSuspendidoNotificacionRequest;
import um.tesoreria.core.hexagonal.notificacion.infrastructure.web.mapper.NotificacionDtoMapper;

@RestController
@RequestMapping({"/notificacion", "/api/tesoreria/core/notificacion"})
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionUseCase service;
    private final MailChequeraUseCase mailChequeraUseCase;
    private final NotificacionDtoMapper mapper;

    @RequierePermiso(value = "sistema.notificacion.consultar", permitirServicio = true)
    @GetMapping("/notifyDeudorChequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    public ResponseEntity<String> notifyDeudorChequera(@PathVariable Integer facultadId,
                                                      @PathVariable Integer tipoChequeraId,
                                                      @PathVariable Long chequeraSerieId) {
        return ResponseEntity.accepted()
                .body(mailChequeraUseCase.notificaDeudorChequera(facultadId, tipoChequeraId, chequeraSerieId));
    }

    @RequierePermiso(value = "sistema.notificacion.consultar", permitirServicio = true)
    @GetMapping("/notaDeudorChequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    public ResponseEntity<String> notaDeudorChequera(@PathVariable Integer facultadId,
                                                    @PathVariable Integer tipoChequeraId,
                                                    @PathVariable Long chequeraSerieId) {
        return ResponseEntity.ok()
                .body(mailChequeraUseCase.notaDeudorChequera(facultadId, tipoChequeraId, chequeraSerieId));
    }

    @RequierePermiso(value = "sistema.notificacion.administrar", permitirServicio = true)
    @PostMapping("/deudorSuspendido")
    public ResponseEntity<String> notifyDeudorSuspendido(
            @RequestBody PersonaSuspendidoNotificacionRequest personaSuspendido) {
        return ResponseEntity.accepted()
                .body(service.notifyDeudorSuspendido(mapper.toDomain(personaSuspendido)));
    }

    @RequierePermiso(value = "sistema.notificacion.consultar", permitirServicio = true)
    @GetMapping("/pagoProveedor/{proveedorMovimientoId}")
    public ResponseEntity<String> notifyPagoProveedor(@PathVariable Long proveedorMovimientoId) {
        return ResponseEntity.accepted().body(service.notifyPagoProveedor(proveedorMovimientoId));
    }

}
