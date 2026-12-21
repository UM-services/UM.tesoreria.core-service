package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.application.exception.UsuarioChequeraGeograficaException;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.UsuarioChequeraGeografica;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.in.CreateUsuarioChequeraGeograficaUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out.UsuarioChequeraGeograficaCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out.UsuarioChequeraGeograficaRepository;

@Component
@RequiredArgsConstructor
public class CreateUsuarioChequeraGeograficaUseCaseImpl implements CreateUsuarioChequeraGeograficaUseCase {

    private final UsuarioChequeraGeograficaRepository repository;
    private final UsuarioChequeraGeograficaCatalogoGateway catalogoGateway;

    @Override
    public UsuarioChequeraGeografica createUsuarioChequeraGeografica(UsuarioChequeraGeografica usuarioChequeraGeografica) {
        if (usuarioChequeraGeografica == null) {
            throw new UsuarioChequeraGeograficaException("La asignación es requerida");
        }
        Long userId = usuarioChequeraGeografica.getUserId();
        Integer geograficaId = usuarioChequeraGeografica.getGeograficaId();
        if (userId == null) {
            throw new UsuarioChequeraGeograficaException("userId es requerido");
        }
        if (geograficaId == null) {
            throw new UsuarioChequeraGeograficaException("geograficaId es requerido");
        }
        if (!catalogoGateway.existsUsuario(userId)) {
            throw new UsuarioChequeraGeograficaException("Cannot find Usuario with id: " + userId);
        }
        var geografica = catalogoGateway.findGeografica(geograficaId)
                .orElseThrow(() -> new UsuarioChequeraGeograficaException("Cannot find Geografica with id: " + geograficaId));
        // Idempotente: si la sede ya está asignada al usuario, se devuelve la asignación existente.
        UsuarioChequeraGeografica result = repository.findByUserIdAndGeograficaId(userId, geograficaId)
                .orElseGet(() -> repository.save(UsuarioChequeraGeografica.builder()
                        .userId(userId)
                        .geograficaId(geograficaId)
                        .build()));
        result.setGeografica(geografica);
        return result;
    }
}
