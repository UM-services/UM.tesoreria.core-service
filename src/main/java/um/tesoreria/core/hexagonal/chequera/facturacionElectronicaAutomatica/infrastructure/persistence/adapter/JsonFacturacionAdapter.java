package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.SerializadorFacturacionPort;

@Component
@RequiredArgsConstructor
public class JsonFacturacionAdapter implements SerializadorFacturacionPort {

    private final ObjectMapper objectMapper;

    @Override
    public String serializar(Object valor) {
        if (valor == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(valor);
        } catch (JacksonException e) {
            throw new IllegalStateException("No se pudo serializar el valor de facturación", e);
        }
    }
}
