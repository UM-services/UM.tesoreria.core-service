package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.FindPersonaKeysByFacultadesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class FindPersonaKeysByFacultadesUseCaseImpl implements FindPersonaKeysByFacultadesUseCase {

    private final ChequeraSerieRepository repository;

    @Override
    public List<String> findPersonaKeysByFacultades(List<Integer> facultadIds) {
        if (facultadIds == null || facultadIds.isEmpty()) {
            return List.of();
        }
        return repository.findPersonaKeysByFacultadIdIn(facultadIds);
    }

}
