package um.tesoreria.core.hexagonal.personas.documento.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.personas.documento.application.exception.DocumentoException;
import um.tesoreria.core.hexagonal.personas.documento.application.service.DocumentoService;
import um.tesoreria.core.hexagonal.personas.documento.infrastructure.web.dto.DocumentoResponse;
import um.tesoreria.core.hexagonal.personas.documento.infrastructure.web.mapper.DocumentoDtoMapper;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"/documento", "/api/tesoreria/core/documento"})
@RequiredArgsConstructor
public class DocumentoController {

    private final DocumentoService documentoService;
    private final DocumentoDtoMapper documentoDtoMapper;

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/")
    public ResponseEntity<List<DocumentoResponse>> findAll() {
        List<DocumentoResponse> responses = documentoService.findAll().stream()
                .map(documentoDtoMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/{documentoId}")
    public ResponseEntity<DocumentoResponse> findByDocumentoId(@PathVariable Integer documentoId) {
        try {
            var domain = documentoService.findByDocumentoId(documentoId);
            return ResponseEntity.ok(documentoDtoMapper.toResponse(domain));
        } catch (DocumentoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "personas.consultar", permitirServicio = true)
    @GetMapping("/guaraniTipoDocumento/{guaraniTipoDocumento}")
    public ResponseEntity<DocumentoResponse> findFirstByGuaraniTipoDocumento(
            @PathVariable Integer guaraniTipoDocumento) {
        try {
            var domain = documentoService.findFirstByGuaraniTipoDocumento(guaraniTipoDocumento);
            return ResponseEntity.ok(documentoDtoMapper.toResponse(domain));
        } catch (DocumentoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

}
