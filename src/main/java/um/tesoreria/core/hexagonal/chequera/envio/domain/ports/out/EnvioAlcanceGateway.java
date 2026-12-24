package um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioAlcance;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioAlcanceLock;

import java.util.Optional;

public interface EnvioAlcanceGateway {

    String TIPO_ENVIO = "ENVIO";

    Optional<EnvioAlcanceLock> ocupado(EnvioAlcance alcance);

    void tomar(EnvioAlcance alcance, String tipo, Long refId, String usuarioLogin);

    void liberarSiCorresponde(EnvioAlcance alcance);

}
