package um.tesoreria.core.hexagonal.consultas.domain.ports.in;

import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;

public interface ChequerasConsultasUseCase {

    ConsultaReporte carrera(Integer lectivoId, Integer geograficaId);

    ConsultaReporte bajasCarrera(Integer lectivoId, Integer geograficaId);

    ConsultaReporte curso(Integer lectivoId);

}
