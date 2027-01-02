package um.tesoreria.core.hexagonal.sistema.tool.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.sistema.tool.domain.ports.in.ToolUseCase;

import java.util.List;

@RestController
@RequestMapping({"/tool", "/api/tesoreria/core/tool"})
@Slf4j
public class ToolController {

    private final ToolUseCase service;

    public ToolController(ToolUseCase service) {
        this.service = service;
    }

    @RequierePermiso(value = "sistema.catalogos.consultar", permitirServicio = true)
    @PostMapping("/mailvalidate")
    public ResponseEntity<Boolean> mailValidate(@RequestBody List<String> mailes) {
        log.debug(mailes.toString());
        return ResponseEntity.ok(service.mailValidate(mailes.getFirst()));
    }

}
