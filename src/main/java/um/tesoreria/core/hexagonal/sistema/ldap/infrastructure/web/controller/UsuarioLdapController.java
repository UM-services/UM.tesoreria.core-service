package um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.sistema.ldap.application.exception.UsuarioLdapException;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.in.UsuarioLdapUseCase;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.dto.UsuarioLdapRequest;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.dto.UsuarioLdapResponse;
import um.tesoreria.core.hexagonal.sistema.ldap.infrastructure.web.mapper.UsuarioLdapDtoMapper;

import java.math.BigDecimal;

@RestController
@RequestMapping({"/usuarioldap", "/api/tesoreria/core/usuarioldap"})
@RequiredArgsConstructor
public class UsuarioLdapController {

    private final UsuarioLdapUseCase service;
    private final UsuarioLdapDtoMapper mapper;

    @RequierePermiso(value = "sistema.ldap.consultar", permitirServicio = true)
    @GetMapping("/documento/{documento}")
    public ResponseEntity<UsuarioLdapResponse> findByDocumento(@PathVariable BigDecimal documento) {
        try {
            return ResponseEntity.ok(mapper.toResponse(service.findByDocumento(documento)));
        } catch (UsuarioLdapException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @RequierePermiso(value = "sistema.ldap.administrar", permitirServicio = true)
    @PostMapping("/")
    public ResponseEntity<UsuarioLdapResponse> add(@RequestBody UsuarioLdapRequest usuarioldap) {
        return ResponseEntity.ok(mapper.toResponse(service.add(mapper.toDomain(usuarioldap))));
    }

    @RequierePermiso(value = "sistema.ldap.consultar", permitirServicio = true)
    @GetMapping("/add")
    public ResponseEntity<UsuarioLdapResponse> addByGet(@RequestParam BigDecimal documento,
                                                        @RequestParam String evento,
                                                        @RequestParam String estado,
                                                        @RequestParam String facultad) {
        return add(new UsuarioLdapRequest(null, documento, evento, estado, facultad));
    }

}
