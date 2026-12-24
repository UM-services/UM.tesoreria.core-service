package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.in.AlcanceLockUseCase;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioAlcance;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioAlcanceLock;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioAlcanceGateway;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EnvioAlcanceGatewayAdapter implements EnvioAlcanceGateway {

    private final AlcanceLockUseCase alcanceLockUseCase;

    @Override
    public Optional<EnvioAlcanceLock> ocupado(EnvioAlcance alcance) {
        return alcanceLockUseCase.ocupado(alcance(alcance))
                .map(lock -> new EnvioAlcanceLock(lock.tipo()));
    }

    @Override
    public void tomar(EnvioAlcance alcance, String tipo, Long refId, String usuarioLogin) {
        alcanceLockUseCase.tomar(alcance(alcance), tipo, refId, usuarioLogin);
    }

    @Override
    public void liberarSiCorresponde(EnvioAlcance alcance) {
        alcanceLockUseCase.liberarSiCorresponde(alcance(alcance));
    }

    private static AlcanceLockUseCase.Alcance alcance(EnvioAlcance alcance) {
        return new AlcanceLockUseCase.Alcance(alcance.lectivoId(), alcance.facultadId(), alcance.geograficaId());
    }

}
