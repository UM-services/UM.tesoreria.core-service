package um.tesoreria.core.hexagonal.consultas.domain.ports.in;

import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;

public interface MorosidadUseCase {

    ConsultaReporte mensual(Integer facultadId, Integer lectivoId, Integer anho, Integer mes, Integer plazo);

    ConsultaReporte global(Integer facultadId, Integer lectivoId, Integer plazo);

}
