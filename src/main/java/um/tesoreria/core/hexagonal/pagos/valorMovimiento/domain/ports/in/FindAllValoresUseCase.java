package um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in;

import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.Valor;

import java.util.List;

public interface FindAllValoresUseCase {

    List<Valor> findAll();
}
