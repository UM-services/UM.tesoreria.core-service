package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.application.service.AlumnoGuaraniService;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.AlumnoGuarani;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PersonalesResultado;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PreuniversitarioSolicitud;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.dto.AlumnoGuaraniRequest;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.dto.PersonalesResponse;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.web.mapper.AlumnoGuaraniDtoMapper;

@RestController
@RequestMapping("/api/tesoreria/core/guarani/alumno")
@RequiredArgsConstructor
@Slf4j
public class AlumnoGuaraniController {

    private final AlumnoGuaraniService alumnoGuaraniService;
    private final AlumnoGuaraniDtoMapper dtoMapper;

    @RequierePermiso(value = "guarani.datos_personales.consultar", permitirServicio = true)
    @PostMapping("/create/preuniversitario")
    public ResponseEntity<AlumnoGuarani> createPreuniversitario(@RequestBody PersonalesResponse request) {
        log.debug("\n\nProcessing AlumnoGuaraniController.createPreuniversitario\n\n");
        PreuniversitarioSolicitud solicitud = dtoMapper.toPreuniversitarioSolicitud(request);
        AlumnoGuarani created = alumnoGuaraniService.createPreuniversitario(solicitud);
        return ResponseEntity.ok(created);
    }

    @RequierePermiso(value = "guarani.datos_personales.consultar", permitirServicio = true)
    @PostMapping("/create/personales")
    public ResponseEntity<PersonalesResponse> createPersonales(@RequestBody AlumnoGuaraniRequest request) {
        log.debug("\n\nProcessing AlumnoGuaraniController.createPersonales\n\n");
        AlumnoGuarani domain = dtoMapper.toDomain(request);
        PersonalesResultado resultado = alumnoGuaraniService.createPersonales(domain);
        PersonalesResponse response = dtoMapper.toPersonalesResponse(resultado, domain);
        return ResponseEntity.ok(response);
    }

}
