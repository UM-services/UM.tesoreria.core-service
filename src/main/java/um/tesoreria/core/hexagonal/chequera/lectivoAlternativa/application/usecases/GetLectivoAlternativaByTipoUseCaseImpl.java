package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.out.LectivoAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetLectivoAlternativaByTipoUseCaseImpl implements GetLectivoAlternativaByTipoUseCase {
    private final LectivoAlternativaRepository repository;

    @Override
    public List<LectivoAlternativa> getLectivoAlternativaByTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId, Integer alternativaId) {
        return repository.findAllByFacultadIdAndLectivoIdAndTipoChequeraIdAndAlternativaId(facultadId, lectivoId, tipoChequeraId, alternativaId);
    }
}
