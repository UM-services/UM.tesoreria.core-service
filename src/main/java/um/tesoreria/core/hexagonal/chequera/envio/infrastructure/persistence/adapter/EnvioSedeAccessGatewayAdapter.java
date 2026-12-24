package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.envio.domain.ports.out.EnvioSedeAccessGateway;

@Component
@RequiredArgsConstructor
public class EnvioSedeAccessGatewayAdapter implements EnvioSedeAccessGateway {

    private final SedeAccessValidator sedeAccessValidator;

    @Override
    public String validarChequeraYObtenerLogin(Long userId, Integer facultadId, Integer tipoChequeraId,
                                               Long chequeraSerieId) {
        return sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId)
                .getLogin();
    }
}
