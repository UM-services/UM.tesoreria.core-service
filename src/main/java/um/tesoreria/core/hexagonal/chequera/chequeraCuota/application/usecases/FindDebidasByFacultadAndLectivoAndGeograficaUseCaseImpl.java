package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.FindDebidasByFacultadAndLectivoAndGeograficaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class FindDebidasByFacultadAndLectivoAndGeograficaUseCaseImpl
        implements FindDebidasByFacultadAndLectivoAndGeograficaUseCase {

    private final ChequeraCuotaRepository repository;

    @Override
    public List<ChequeraCuota> findAllDebidas(Integer facultadId, Integer tipoChequeraId, Integer lectivoId,
                                              Integer geograficaId, OffsetDateTime referencia) {
        if (tipoChequeraId != null && tipoChequeraId > 0) {
            return repository.findAllDebidasByFacultadAndTipoChequeraAndLectivoAndGeografica(facultadId,
                    tipoChequeraId, lectivoId, geograficaId, referencia);
        }
        return repository.findAllDebidasByFacultadAndLectivoAndGeografica(facultadId, lectivoId, geograficaId,
                referencia);
    }

}
