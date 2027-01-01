package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.in.GetLectivoAlternativaByFacultadLectivoTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.ports.out.LectivoAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetLectivoAlternativaByFacultadLectivoTipoUseCaseImpl implements GetLectivoAlternativaByFacultadLectivoTipoUseCase {
    private final LectivoAlternativaRepository repository;

    @Override
    public List<LectivoAlternativa> getLectivoAlternativaByFacultadLectivoTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return repository.findAllByFacultadIdAndLectivoIdAndTipoChequeraId(facultadId, lectivoId, tipoChequeraId);
    }
}
