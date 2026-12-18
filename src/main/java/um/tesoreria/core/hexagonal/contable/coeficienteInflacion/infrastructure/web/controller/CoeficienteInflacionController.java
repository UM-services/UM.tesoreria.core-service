package um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.application.exception.CoeficienteInflacionNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.FindCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.domain.ports.in.SaveCoeficienteInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto.CoeficienteInflacionRequest;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.dto.CoeficienteInflacionResponse;
import um.tesoreria.core.hexagonal.contable.coeficienteInflacion.infrastructure.web.mapper.CoeficienteInflacionDtoMapper;

/**
 * Coeficiente del ajuste por inflación. La ruta lleva la "I" mayúscula a propósito: el CRUD legacy
 * ({@code /coeficienteinflacion}) sigue vivo para el VB6 y Spring distingue mayúsculas. El bean lleva nombre
 * propio porque el legacy {@code um.tesoreria.core.controller.CoeficienteInflacionController} se llama igual
 * y Spring no admite dos beans con el mismo nombre.
 */
@RestController("coeficienteInflacionHexagonalController")
@RequestMapping({"/coeficienteInflacion", "/api/tesoreria/core/coeficienteInflacion"})
@RequiredArgsConstructor
public class CoeficienteInflacionController {

    private final FindCoeficienteInflacionUseCase findUseCase;
    private final SaveCoeficienteInflacionUseCase saveUseCase;
    private final CoeficienteInflacionDtoMapper mapper;

    @GetMapping("/{anho}/{mes}")
    public ResponseEntity<CoeficienteInflacionResponse> findByUnique(@PathVariable Integer anho,
                                                                     @PathVariable Integer mes) {
        try {
            return ResponseEntity.ok(mapper.toResponse(findUseCase.findByUnique(anho, mes)));
        } catch (CoeficienteInflacionNoEncontradoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    @PutMapping("/{anho}/{mes}")
    public ResponseEntity<CoeficienteInflacionResponse> guardar(@PathVariable Integer anho,
                                                                @PathVariable Integer mes,
                                                                @RequestBody CoeficienteInflacionRequest request) {
        try {
            return ResponseEntity.ok(mapper.toResponse(saveUseCase.guardar(anho, mes, request.coeficiente())));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            // Dos altas simultáneas del mismo mes: la clave única (año, mes) frena a la segunda.
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El coeficiente de " + mes + "/" + anho + " se guardó al mismo tiempo desde otro lado; reintentá");
        }
    }
}