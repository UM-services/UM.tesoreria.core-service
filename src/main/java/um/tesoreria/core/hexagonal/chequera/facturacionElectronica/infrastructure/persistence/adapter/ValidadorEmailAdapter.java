package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.ports.out.ValidadorEmailPort;
import um.tesoreria.core.service.facade.ToolService;

/**
 * Adaptador de validación de e-mail sobre el servicio existente de herramientas.
 */
@Component
@RequiredArgsConstructor
public class ValidadorEmailAdapter implements ValidadorEmailPort {

    private final ToolService toolService;

    @Override
    public boolean esValido(String email) {
        return toolService.mailValidate(email);
    }
}
