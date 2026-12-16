package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.adapter;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.SerializadorFacturacionPort;
import um.tesoreria.core.util.Jsonifier;

@Component
public class JsonFacturacionAdapter implements SerializadorFacturacionPort {

    @Override
    public String serializar(Object valor) {
        if (valor == null) {
            return null;
        }
        return Jsonifier.builder(valor).pretty(false).build();
    }
}
