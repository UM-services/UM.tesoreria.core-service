package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.exception.UsuarioChequeraFacultadException;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.in.CreateUsuarioChequeraFacultadUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadRepository;

@Component
@RequiredArgsConstructor
public class CreateUsuarioChequeraFacultadUseCaseImpl implements CreateUsuarioChequeraFacultadUseCase {

    private final UsuarioChequeraFacultadRepository repository;
    private final UsuarioChequeraFacultadCatalogoGateway catalogoGateway;

    @Override
    public UsuarioChequeraFacultad createUsuarioChequeraFacultad(UsuarioChequeraFacultad usuarioChequeraFacultad) {
        if (usuarioChequeraFacultad == null) {
            throw new UsuarioChequeraFacultadException("La asignación es requerida");
        }
        Long userId = usuarioChequeraFacultad.getUserId();
        Integer facultadId = usuarioChequeraFacultad.getFacultadId();
        if (userId == null) {
            throw new UsuarioChequeraFacultadException("userId es requerido");
        }
        if (facultadId == null) {
            throw new UsuarioChequeraFacultadException("facultadId es requerido");
        }
        var usuario = catalogoGateway.findUsuario(userId)
                .orElseThrow(() -> new UsuarioChequeraFacultadException("Cannot find Usuario with id: " + userId));
        var facultad = catalogoGateway.findFacultad(facultadId)
                .orElseThrow(() -> new UsuarioChequeraFacultadException("Cannot find Facultad with id: " + facultadId));
        // Idempotente: si la facultad ya está asignada al usuario, se devuelve la asignación existente.
        UsuarioChequeraFacultad result = repository.findByUserIdAndFacultadId(userId, facultadId)
                .orElseGet(() -> repository.save(UsuarioChequeraFacultad.builder()
                        .userId(userId)
                        .facultadId(facultadId)
                        .build()));
        result.setUsuario(usuario);
        result.setFacultad(facultad);
        return result;
    }
}
