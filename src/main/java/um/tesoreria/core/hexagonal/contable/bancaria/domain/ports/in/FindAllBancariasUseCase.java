package um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria;

import java.util.List;

public interface FindAllBancariasUseCase {

    List<Bancaria> findAll();
}
