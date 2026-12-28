package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.in.AlcanceLockUseCase;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionAlcanceGateway;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class EmisionAlcanceGatewayAdapter implements EmisionAlcanceGateway {

    private static final String TIPO_GENERACION = "GENERACION";

    private final AlcanceLockUseCase alcanceLockUseCase;

    @Override
    public Optional<LockOcupado> ocupado(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        return alcanceLockUseCase.ocupado(alcance(lectivoId, facultadId, geograficaId))
                .map(lock -> new LockOcupado(lock.tipo()));
    }

    @Override
    public void tomarGeneracion(Integer lectivoId, Integer facultadId, Integer geograficaId, String usuarioLogin) {
        alcanceLockUseCase.tomar(alcance(lectivoId, facultadId, geograficaId), TIPO_GENERACION, null, usuarioLogin);
    }

    @Override
    public void liberarSiCorresponde(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        alcanceLockUseCase.liberarSiCorresponde(alcance(lectivoId, facultadId, geograficaId));
    }

    private static AlcanceLockUseCase.Alcance alcance(Integer lectivoId, Integer facultadId, Integer geograficaId) {
        return new AlcanceLockUseCase.Alcance(lectivoId, facultadId, geograficaId);
    }
}
