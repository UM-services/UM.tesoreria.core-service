package um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.application.exception.ArancelCalculoException;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculo;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.ArancelCalculoSemestre;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.model.CalcularArancelCommand;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.domain.ports.in.CalcularArancelUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto.ArancelAlumnoRequest;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto.ArancelAlumnoResponse;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto.ArancelCalculoResponse;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto.CalcularArancelLoteRequest;
import um.tesoreria.core.hexagonal.chequera.arancelCalculo.infrastructure.web.dto.CalcularArancelRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tesoreria/core/arancel")
@RequiredArgsConstructor
public class ArancelCalculoController {

    private final CalcularArancelUseCase useCase;

    @PostMapping("/calculo")
    @RequierePermiso(value = "chequeras.arancel.calcular", permitirServicio = true)
    public ResponseEntity<ArancelCalculoResponse> calcular(@Valid @RequestBody CalcularArancelRequest request) {
        try {
            ArancelCalculo calculo = useCase.calcular(new CalcularArancelCommand(
                    request.getFacultadId(), request.getTipoChequeraId(), request.getChequeraSerieId()));
            return ResponseEntity.ok(toResponse(calculo));
        } catch (ArancelCalculoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @PostMapping("/calculo/lote")
    @RequierePermiso(value = "chequeras.arancel.calcular", permitirServicio = true)
    public ResponseEntity<List<ArancelAlumnoResponse>> calcularLote(
            @Valid @RequestBody CalcularArancelLoteRequest request) {
        List<ArancelAlumnoResponse> responses = new ArrayList<>();
        for (ArancelAlumnoRequest alumno : request.getAlumnos()) {
            try {
                ArancelCalculo calculo = useCase.calcularAlumno(
                        alumno.getDocumento(),
                        request.getAnioAcademico(),
                        request.getResponsableAcademicaId(),
                        request.getUbicacionId(),
                        alumno.getPlanVersion());
                responses.add(ArancelAlumnoResponse.builder()
                        .alumno(alumno.getAlumno())
                        .persona(alumno.getPersona())
                        .semestre1(toResponse(calculo.getSemestre1()))
                        .semestre2(toResponse(calculo.getSemestre2()))
                        .advertencias(calculo.getAdvertencias())
                        .build());
            } catch (RuntimeException e) {
                responses.add(ArancelAlumnoResponse.builder()
                        .alumno(alumno.getAlumno())
                        .persona(alumno.getPersona())
                        .advertencias(List.of("No se pudo calcular: " + e.getMessage()))
                        .build());
            }
        }
        return ResponseEntity.ok(responses);
    }

    private ArancelCalculoResponse toResponse(ArancelCalculo calculo) {
        return ArancelCalculoResponse.builder()
                .semestre1(toResponse(calculo.getSemestre1()))
                .semestre2(toResponse(calculo.getSemestre2()))
                .destinoCuotas(Map.of("semestre1", "1-2", "semestre2", "3-4"))
                .advertencias(calculo.getAdvertencias())
                .build();
    }

    private ArancelCalculoResponse.SemestreResponse toResponse(ArancelCalculoSemestre semestre) {
        if (semestre == null) {
            return null;
        }
        return ArancelCalculoResponse.SemestreResponse.builder()
                .curso(semestre.getCurso())
                .cantidad(semestre.getCantidad())
                .cursa(semestre.getCursa())
                .limite(semestre.getLimite())
                .tipo(semestre.getTipo() == null ? null : semestre.getTipo().name())
                .build();
    }
}
