package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.model.GeograficaResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraGeografica.domain.ports.out.UsuarioChequeraGeograficaCatalogoGateway;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UsuarioChequeraGeograficaCatalogoGatewayAdapter implements UsuarioChequeraGeograficaCatalogoGateway {

    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;

    @Override
    public boolean existsUsuario(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId).isPresent();
    }

    @Override
    public Optional<GeograficaResumen> findGeografica(Integer geograficaId) {
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId)
                .map(geografica -> GeograficaResumen.builder()
                        .geograficaId(geografica.getGeograficaId())
                        .nombre(geografica.getNombre())
                        .sinChequera(geografica.getSinChequera())
                        .build());
    }

    @Override
    public List<GeograficaResumen> findAllGeograficas() {
        return getAllGeograficasUseCase.getAllGeograficas().stream()
                .map(geografica -> GeograficaResumen.builder()
                        .geograficaId(geografica.getGeograficaId())
                        .nombre(geografica.getNombre())
                        .sinChequera(geografica.getSinChequera())
                        .build())
                .toList();
    }
}
