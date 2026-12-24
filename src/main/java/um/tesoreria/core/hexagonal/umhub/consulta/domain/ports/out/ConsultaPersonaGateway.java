package um.tesoreria.core.hexagonal.umhub.consulta.domain.ports.out;

import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaDomicilioDatos;
import um.tesoreria.core.hexagonal.umhub.consulta.domain.model.ConsultaPersonaDatos;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ConsultaPersonaGateway {

    List<ConsultaPersonaDatos> findByNumeroDocumento(BigDecimal numeroDocumento);

    String findDocumentoNombre(Integer documentoId);

    Optional<ConsultaDomicilioDatos> findDomicilioByPersonaId(BigDecimal personaId);

}
