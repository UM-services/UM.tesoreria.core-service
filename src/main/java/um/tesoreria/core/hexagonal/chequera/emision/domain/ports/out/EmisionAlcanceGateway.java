package um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out;

import java.util.Optional;

/** Bloqueo de alcance (lectivo + facultad + sede) de los trabajos masivos. */
public interface EmisionAlcanceGateway {

    Optional<LockOcupado> ocupado(Integer lectivoId, Integer facultadId, Integer geograficaId);

    void tomarGeneracion(Integer lectivoId, Integer facultadId, Integer geograficaId, String usuarioLogin);

    void liberarSiCorresponde(Integer lectivoId, Integer facultadId, Integer geograficaId);

    record LockOcupado(String tipo) {
    }
}
