package um.tesoreria.core.hexagonal.chequera.eliminacion.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraConPagosException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.exception.ChequeraSerieEliminacionException;
import um.tesoreria.core.hexagonal.chequera.eliminacion.application.service.ChequeraEliminacionService;

@RestController
@RequestMapping("/api/tesoreria/core/chequera")
@RequiredArgsConstructor
public class ChequeraEliminacionController {

    private final ChequeraEliminacionService service;
    private final SedeAccessValidator sedeAccessValidator;

    /**
     * Elimina una chequera sólo si no tiene pagos asociados. El endpoint legacy
     * {@code DELETE /chequera/delete/...} se conserva para el reemplazo y no debe
     * usarse desde la UI nueva.
     */
    @DeleteMapping("/eliminar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    @RequierePermiso(value = "chequeras.eliminar", permitirServicio = true)
    public ResponseEntity<Void> eliminar(@PathVariable Integer facultadId,
                                         @PathVariable Integer tipoChequeraId,
                                         @PathVariable Long chequeraSerieId,
                                         @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                 required = false) Long userId) {
        try {
            var usuario = sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId,
                    chequeraSerieId);
            service.eliminar(facultadId, tipoChequeraId, chequeraSerieId, usuario.getLogin());
            return ResponseEntity.noContent().build();
        } catch (ChequeraConPagosException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (ChequeraSerieEliminacionException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    /**
     * Desasigna la persona de la chequera (persona/documento en 0). Se permite
     * aunque la chequera tenga pagos, igual que el legacy.
     */
    @PostMapping("/desasignar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}")
    @RequierePermiso(value = "chequeras.modificar", permitirServicio = true)
    public ResponseEntity<Void> desasignar(@PathVariable Integer facultadId,
                                           @PathVariable Integer tipoChequeraId,
                                           @PathVariable Long chequeraSerieId,
                                           @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER,
                                                   required = false) Long userId) {
        try {
            sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
            service.desasignar(facultadId, tipoChequeraId, chequeraSerieId);
            return ResponseEntity.noContent().build();
        } catch (ChequeraSerieEliminacionException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

}
