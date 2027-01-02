package um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.PayPerTicFileUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.infrastructure.web.dto.PayPerTicFileRequest;

import java.io.IOException;
import java.time.OffsetDateTime;

import static um.tesoreria.core.util.Tool.generateFile;

@RestController
@RequestMapping({"/payperticfile", "/api/tesoreria/core/payperticfile"})
@RequiredArgsConstructor
public class PayPerTicFileController {

    private final PayPerTicFileUseCase service;

    @RequierePermiso(value = "chequeras.cobranzas.generar", permitirServicio = true)
    @GetMapping("/generate/{filename_return}/{desde}/{hasta}")
    public ResponseEntity<Resource> generate(@PathVariable String filename_return,
                                             @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime desde,
                                             @PathVariable @DateTimeFormat(iso = ISO.DATE_TIME) OffsetDateTime hasta)
            throws IOException {
        return generateFile(service.generate(desde, hasta), filename_return);
    }

    @RequierePermiso(value = "chequeras.cobranzas.importar", permitirServicio = true)
    @PostMapping("/upload")
    public ResponseEntity<Void> upload(@RequestBody PayPerTicFileRequest fileinfo) {
        service.upload(fileinfo.filename(), fileinfo.base64());
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}
