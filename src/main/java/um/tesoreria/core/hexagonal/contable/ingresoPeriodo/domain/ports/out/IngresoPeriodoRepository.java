package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.model.IngresoPeriodo;

import java.util.List;

public interface IngresoPeriodoRepository {
    List<IngresoPeriodo> findAllByAnhoAndMes(Integer anho, Integer mes);
}
