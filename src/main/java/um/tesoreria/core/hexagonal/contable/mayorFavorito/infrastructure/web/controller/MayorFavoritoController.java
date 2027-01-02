package um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.controller;

import um.tesoreria.core.configuration.security.RequierePermiso;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermisoInterceptor;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoDuplicadoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.application.exception.MayorFavoritoNoEncontradoException;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.model.MayorFavorito;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.CreateMayorFavoritoUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.DeleteMayorFavoritoUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.domain.ports.in.ListMayorFavoritosUseCase;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.dto.MayorFavoritoRequest;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.dto.MayorFavoritoResponse;
import um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.web.mapper.MayorFavoritoDtoMapper;

import java.util.List;

/**
 * Grupos de cuentas favoritos del Mayor. Son de cada usuario: se identifica con el header
 * {@code X-User-Id}, el mismo que usan el resto de los endpoints hasta que exista JWT.
 */
@RestController
@RequestMapping({"/balance/mayor/favorito", "/api/tesoreria/core/balance/mayor/favorito"})
@RequiredArgsConstructor
public class MayorFavoritoController {

    private final ListMayorFavoritosUseCase listUseCase;
    private final CreateMayorFavoritoUseCase createUseCase;
    private final DeleteMayorFavoritoUseCase deleteUseCase;
    private final MayorFavoritoDtoMapper mapper;

    @RequierePermiso(value = "contable.mayor.consultar", permitirServicio = true)
    @GetMapping
    public ResponseEntity<List<MayorFavoritoResponse>> listar(
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long usuarioId) {
        return ResponseEntity.ok(listUseCase.listar(identidad(usuarioId)).stream().map(mapper::toResponse).toList());
    }

    @RequierePermiso(value = "contable.mayor.consultar", permitirServicio = true)
    @PostMapping
    public ResponseEntity<MayorFavoritoResponse> crear(
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long usuarioId,
            @RequestBody MayorFavoritoRequest request) {
        try {
            MayorFavorito creado = createUseCase.crear(identidad(usuarioId), request.nombre(), request.cuentas());
            return ResponseEntity.status(HttpStatus.CREATED).body(mapper.toResponse(creado));
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (MayorFavoritoDuplicadoException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (DataIntegrityViolationException e) {
            // Carrera entre dos altas con el mismo nombre: la clave única del usuario la frena.
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya tenés un favorito llamado \"" + request.nombre() + "\"");
        }
    }

    @RequierePermiso(value = "contable.mayor.consultar", permitirServicio = true)
    @DeleteMapping("/{favoritoId}")
    public ResponseEntity<Void> eliminar(
            @RequestHeader(name = RequierePermisoInterceptor.USER_ID_HEADER, required = false) Long usuarioId,
            @PathVariable Long favoritoId) {
        try {
            deleteUseCase.eliminar(identidad(usuarioId), favoritoId);
            return ResponseEntity.noContent().build();
        } catch (MayorFavoritoNoEncontradoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        }
    }

    private Long identidad(Long usuarioId) {
        if (usuarioId == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Falta la identidad del usuario");
        }
        return usuarioId;
    }
}