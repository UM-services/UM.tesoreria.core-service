package um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoSedePort;

/** Adaptador del alcance por sede sobre el validador transversal. */
@Component
@RequiredArgsConstructor
public class OrdenPagoSedeAdapter implements OrdenPagoSedePort {

    private final SedeAccessValidator sedeAccessValidator;

    @Override
    public Integer resolverGeografica(Long userId) {
        return sedeAccessValidator.resolverGeografica(userId, null);
    }

    @Override
    public void validarAlcanceGlobal(Long userId) {
        sedeAccessValidator.validarAlcanceGlobal(userId);
    }
}
