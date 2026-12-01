package um.tesoreria.core.hexagonal.consultas.domain.ports.in;

import um.tesoreria.core.hexagonal.consultas.domain.model.ConsultaReporte;

public interface DeudoresPeriodoUseCase {

    ConsultaReporte generar(Integer anho, Integer mes, Integer geograficaId, boolean detalle);

}
