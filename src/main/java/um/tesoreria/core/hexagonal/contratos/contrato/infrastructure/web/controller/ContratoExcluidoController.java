package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.in.ContratoExcluidoUseCase;
import um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.web.dto.ContratoExcluidoResponse;

import java.util.List;

@RestController
@RequestMapping({"/contratoexcluido", "/api/tesoreria/core/contratoexcluido"})
@RequiredArgsConstructor
public class ContratoExcluidoController {

    private final ContratoExcluidoUseCase service;

    @RequierePermiso(value = "contratados.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<ContratoExcluidoResponse>> findAll() {
        return ResponseEntity.ok(service.findAll().stream()
                .map(c -> new ContratoExcluidoResponse(c.getPersonakey(), c.getPersonaId(), c.getDocumentoId(),
                        c.getApellidonombre(), c.getTotal()))
                .toList());
    }
}
