package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.GeograficaResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.UsuarioChequeraGeografica;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.in.GetUsuarioChequeraGeograficasByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out.UsuarioChequeraGeograficaCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out.UsuarioChequeraGeograficaRepository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetUsuarioChequeraGeograficasByUserIdUseCaseImpl implements GetUsuarioChequeraGeograficasByUserIdUseCase {

    private final UsuarioChequeraGeograficaRepository repository;
    private final UsuarioChequeraGeograficaCatalogoGateway catalogoGateway;

    @Override
    public List<UsuarioChequeraGeografica> getByUserId(Long userId) {
        List<UsuarioChequeraGeografica> asignaciones = repository.findAllByUserId(userId);
        if (asignaciones.isEmpty()) {
            return asignaciones;
        }
        Map<Integer, GeograficaResumen> geograficas = catalogoGateway.findAllGeograficas().stream()
                .filter(geografica -> geografica.getGeograficaId() != null)
                .collect(Collectors.toMap(GeograficaResumen::getGeograficaId, Function.identity(), (a, b) -> a));
        for (UsuarioChequeraGeografica asignacion : asignaciones) {
            if (asignacion.getGeograficaId() != null) {
                asignacion.setGeografica(geograficas.get(asignacion.getGeograficaId()));
            }
        }
        return asignaciones;
    }
}
