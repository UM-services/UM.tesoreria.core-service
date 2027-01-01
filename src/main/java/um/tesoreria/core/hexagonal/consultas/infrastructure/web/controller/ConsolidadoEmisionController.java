package um.tesoreria.core.hexagonal.consultas.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.consultas.domain.model.ConsolidadoEmisionChequera;
import um.tesoreria.core.hexagonal.consultas.domain.ports.in.ConsolidadoEmisionUseCase;

import java.util.List;

/**
 * Datos del "Consolidado de Emisión de Chequeras".
 *
 * <p>Lo consume {@code tesoreria-report} para generar el XLSX y el PDF. El
 * permiso se controla en la pantalla y en el endpoint público de report; este
 * endpoint interno no lleva {@link um.tesoreria.core.configuration.security.RequierePermiso}
 * porque el servicio de reportes no envía identidad de usuario.</p>
 */
@RestController
@RequestMapping("/api/tesoreria/core/consultas/chequeras/consolidado")
@RequiredArgsConstructor
public class ConsolidadoEmisionController {

    private final ConsolidadoEmisionUseCase useCase;

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @GetMapping("/{anho}/{mes}/{plazo}")
    public ResponseEntity<List<ConsolidadoEmisionChequera>> consolidar(@PathVariable Integer anho,
                                                                       @PathVariable Integer mes,
                                                                       @PathVariable Integer plazo) {
        return ResponseEntity.ok(useCase.consolidar(anho, mes, plazo));
    }

}
