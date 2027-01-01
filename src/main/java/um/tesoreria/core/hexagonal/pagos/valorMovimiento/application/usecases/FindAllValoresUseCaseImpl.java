package um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.Valor;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.in.FindAllValoresUseCase;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.ports.out.ValorRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindAllValoresUseCaseImpl implements FindAllValoresUseCase {

    private final ValorRepository valorRepository;

    @Override
    public List<Valor> findAll() {
        return valorRepository.findAll();
    }
}
