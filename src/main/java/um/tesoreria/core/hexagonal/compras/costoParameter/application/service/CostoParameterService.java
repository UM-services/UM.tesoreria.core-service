package um.tesoreria.core.hexagonal.compras.costoParameter.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.compras.costoParameter.domain.model.CostoParameter;
import um.tesoreria.core.hexagonal.compras.costoParameter.domain.ports.out.CostoParameterGateway;

@Service
@RequiredArgsConstructor
public class CostoParameterService {

    private final CostoParameterGateway gateway;

    public CostoParameter findParameters() {
        return gateway.findParameters();
    }
}
