package um.tesoreria.core.hexagonal.chequera.pagarFile.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.chequera.pagarFile.domain.ports.in.PagarFileUseCase;

import java.io.IOException;
import java.time.OffsetDateTime;

import static um.tesoreria.core.util.Tool.generateFile;

@RestController
@RequestMapping({"/pagarfile", "/api/tesoreria/core/pagarfile"})
@RequiredArgsConstructor
public class PagarFileController {

    private final PagarFileUseCase service;

    @RequierePermiso(value = "chequeras.consultar", permitirServicio = true)
    @GetMapping("/generate/{desde}/{hasta}")
    public ResponseEntity<Resource> generateFiles(
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime desde,
            @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime hasta) throws IOException {
        String filename = service.generateFiles(desde, hasta);
        return generateFile(filename, filename);
    }

}
