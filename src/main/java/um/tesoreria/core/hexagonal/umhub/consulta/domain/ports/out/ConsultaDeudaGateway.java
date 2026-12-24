package um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out;

import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDeudaTipo;

import java.math.BigDecimal;

public interface ConsultaDeudaGateway {

    ConsultaDeudaTipo getDeuda(BigDecimal numeroDocumento, Integer documentoId, boolean extended);

}
