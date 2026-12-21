package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.in.SedeAccessUseCase;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.SedeAccessPort;

/**
 * Adaptador de alcance por sede sobre el validador transversal existente.
 */
@Component
@RequiredArgsConstructor
public class SedeAccessAdapter implements SedeAccessPort, SedeAccessUseCase {

    private final SedeAccessValidator sedeAccessValidator;

    @Override
    public void validarChequera(Long userId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        sedeAccessValidator.validarChequera(userId, facultadId, tipoChequeraId, chequeraSerieId);
    }

    @Override
    public void validarAlcanceGlobal(Long userId) {
        sedeAccessValidator.validarAlcanceGlobal(userId);
    }
}
