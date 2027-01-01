package um.tesoreria.core.hexagonal.personas.persona.domain.ports.out;

import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaPreferenciaMercadoPago;

public interface PersonaMercadoPagoGateway {

    boolean isPreferenceOnDeuda();

    PersonaPreferenciaMercadoPago makePreference(Long chequeraCuotaId);

    PersonaPreferenciaMercadoPago makeContextCuota(Long chequeraCuotaId);

}
