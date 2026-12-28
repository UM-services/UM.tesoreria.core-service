package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioUsuarioGateway;
import um.tesoreria.core.hexagonal.usuarios.usuario.domain.ports.in.GetUsuarioByIdUseCase;

@Component
@RequiredArgsConstructor
public class EnvioUsuarioGatewayAdapter implements EnvioUsuarioGateway {

    private final GetUsuarioByIdUseCase getUsuarioByIdUseCase;

    @Override
    public String findLoginByUserId(Long userId) {
        return getUsuarioByIdUseCase.getUsuarioById(userId)
                .map(usuario -> usuario.getLogin())
                .orElse(null);
    }

}
