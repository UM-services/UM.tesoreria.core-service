package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.model.IngresoPeriodo;

import java.util.List;

public interface IngresoPeriodoUseCase {
    List<IngresoPeriodo> findAllByPeriodo(Integer anho, Integer mes);
}
