package um.tesoreria.core.hexagonal.chequera.alcance.domain.ports.in;

import java.util.List;
import java.util.Optional;

public interface AlcanceLockUseCase {

    Optional<Lock> ocupado(Alcance alcance);

    void tomar(Alcance alcance, String tipo, Long refId, String usuarioLogin);

    void liberar(Alcance alcance);

    void liberarSiCorresponde(Alcance alcance);

    List<Lock> todos();

    record Alcance(Integer lectivoId, Integer facultadId, Integer geograficaId) {
    }

    record Lock(Integer lectivoId, Integer facultadId, Integer geograficaId, String tipo, Long refId,
                String usuarioLogin) {
    }
}
