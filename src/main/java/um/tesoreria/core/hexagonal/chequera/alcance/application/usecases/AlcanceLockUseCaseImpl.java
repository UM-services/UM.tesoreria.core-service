package um.tesoreria.core.hexagonal.chequera.alcance.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.alcance.application.AlcanceLockService;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceChequera;
import um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.in.AlcanceLockUseCase;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AlcanceLockUseCaseImpl implements AlcanceLockUseCase {

    private final AlcanceLockService service;

    @Override
    public Optional<Lock> ocupado(Alcance alcance) {
        return service.ocupado(toAlcance(alcance)).map(this::toLock);
    }

    @Override
    public void tomar(Alcance alcance, String tipo, Long refId, String usuarioLogin) {
        service.tomar(toAlcance(alcance), tipo, refId, usuarioLogin);
    }

    @Override
    public void liberar(Alcance alcance) {
        service.liberar(toAlcance(alcance));
    }

    @Override
    public void liberarSiCorresponde(Alcance alcance) {
        service.liberarSiCorresponde(toAlcance(alcance));
    }

    @Override
    public List<Lock> todos() {
        return service.todos().stream().map(this::toLock).toList();
    }

    private static AlcanceChequera toAlcance(Alcance alcance) {
        return new AlcanceChequera(alcance.lectivoId(), alcance.facultadId(), alcance.geograficaId());
    }

    private Lock toLock(um.tesoreria.core.hexagonal.chequera.alcance.domain.model.AlcanceLock lock) {
        return new Lock(lock.getLectivoId(), lock.getFacultadId(), lock.getGeograficaId(), lock.getTipo(),
                lock.getRefId(), lock.getUsuarioLogin());
    }
}
