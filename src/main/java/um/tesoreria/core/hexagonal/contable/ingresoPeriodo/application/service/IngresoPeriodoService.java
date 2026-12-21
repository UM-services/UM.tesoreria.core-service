package um.tesoreria.core.hexagonal.contable.ingresoPeriodo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.model.IngresoPeriodo;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.ports.in.IngresoPeriodoUseCase;
import um.tesoreria.core.hexagonal.contable.ingresoPeriodo.domain.ports.out.IngresoPeriodoRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class IngresoPeriodoService implements IngresoPeriodoUseCase {

    private final IngresoPeriodoRepository repository;

    @Override
    public List<IngresoPeriodo> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }
}
