package um.tesoreria.core.hexagonal.compras.compra.infrastructure.security;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionSedePort;

/** Adaptador del alcance por sede sobre el validador transversal. */
@Component
@RequiredArgsConstructor
public class OrdenPagoEliminacionSedeAdapter implements OrdenPagoEliminacionSedePort {

    private final SedeAccessValidator sedeAccessValidator;

    @Override
    public Integer resolverGeografica(Long userId) {
        return sedeAccessValidator.resolverGeografica(userId, null);
    }

    @Override
    public void validarGeografica(Long userId, Integer geograficaId) {
        sedeAccessValidator.validarGeografica(userId, geograficaId);
    }
}
