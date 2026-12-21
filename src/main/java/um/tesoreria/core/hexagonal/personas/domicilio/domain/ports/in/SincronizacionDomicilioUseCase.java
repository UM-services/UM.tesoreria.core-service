package um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in;

import java.math.BigDecimal;

public interface SincronizacionDomicilioUseCase {
    void actualizarEmailInstitucional(BigDecimal personaId, Integer documentoId, String email);
    void ensureSpoterDomicilio(BigDecimal personaId, Integer documentoId, String celular, Integer facultadId,
                               String emailPersonal);
}
