package um.tesoreria.core.hexagonal.compras.costoParameter.domain.ports.out;

import um.tesoreria.core.hexagonal.compras.costoParameter.domain.model.CostoParameter;

public interface CostoParameterGateway {

    CostoParameter findParameters();
}
