package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.application.exception.UsuarioChequeraClaseChequeraException;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.UsuarioChequeraClaseChequera;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.in.CreateUsuarioChequeraClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out.UsuarioChequeraClaseChequeraCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out.UsuarioChequeraClaseChequeraRepository;

@Component
@RequiredArgsConstructor
public class CreateUsuarioChequeraClaseChequeraUseCaseImpl implements CreateUsuarioChequeraClaseChequeraUseCase {

    private final UsuarioChequeraClaseChequeraRepository repository;
    private final UsuarioChequeraClaseChequeraCatalogoGateway catalogoGateway;

    @Override
    public UsuarioChequeraClaseChequera createUsuarioChequeraClaseChequera(UsuarioChequeraClaseChequera usuarioChequeraClaseChequera) {
        if (usuarioChequeraClaseChequera == null) {
            throw new UsuarioChequeraClaseChequeraException("La asignación es requerida");
        }
        Long userId = usuarioChequeraClaseChequera.getUserId();
        Integer claseChequeraId = usuarioChequeraClaseChequera.getClaseChequeraId();
        if (userId == null) {
            throw new UsuarioChequeraClaseChequeraException("userId es requerido");
        }
        if (claseChequeraId == null) {
            throw new UsuarioChequeraClaseChequeraException("claseChequeraId es requerido");
        }
        if (!catalogoGateway.existsUsuario(userId)) {
            throw new UsuarioChequeraClaseChequeraException("Cannot find Usuario with id: " + userId);
        }
        var claseChequera = catalogoGateway.findClaseChequera(claseChequeraId)
                .orElseThrow(() -> new UsuarioChequeraClaseChequeraException("Cannot find ClaseChequera with id: " + claseChequeraId));
        // Idempotente: si la clase ya está asignada al usuario, se devuelve la asignación existente.
        UsuarioChequeraClaseChequera result = repository.findByUserIdAndClaseChequeraId(userId, claseChequeraId)
                .orElseGet(() -> repository.save(UsuarioChequeraClaseChequera.builder()
                        .userId(userId)
                        .claseChequeraId(claseChequeraId)
                        .build()));
        result.setClaseChequera(claseChequera);
        return result;
    }
}
