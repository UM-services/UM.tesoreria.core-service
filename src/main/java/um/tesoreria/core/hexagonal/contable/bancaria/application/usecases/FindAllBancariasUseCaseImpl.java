package um.tesoreria.core.hexagonal.contable.bancaria.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.FindAllBancariasUseCase;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.out.BancariaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindAllBancariasUseCaseImpl implements FindAllBancariasUseCase {

    private final BancariaRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<Bancaria> findAll() {
        return repository.findAll();
    }
}
