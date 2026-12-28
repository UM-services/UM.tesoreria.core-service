package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in;

import um.tesoreria.core.hexagonal.personas.domicilio.domain.model.Domicilio;

import java.math.BigDecimal;

public interface CreateDomicilioReservaVacanteUseCase {

    Domicilio create(Request request);

    record Request(BigDecimal personaId, Integer documentoId, String emailPersonal) {
    }
}
