package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.out.LectivoAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetLectivoAlternativaByUniqueUseCaseImpl implements GetLectivoAlternativaByUniqueUseCase {
    private final LectivoAlternativaRepository repository;

    @Override
    public Optional<LectivoAlternativa> getLectivoAlternativaByUnique(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer productoId, Integer alternativaId) {
        return repository.findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoIdAndAlternativaId(facultadId, lectivoId, tipoChequeraId, productoId, alternativaId);
    }
}
