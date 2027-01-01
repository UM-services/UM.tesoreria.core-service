package um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.TipoChequeraLectivoSedeUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraLectivoSedeRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TipoChequeraLectivoSedeService implements TipoChequeraLectivoSedeUseCase {

    private final TipoChequeraLectivoSedeRepository repository;

    @Override
    public List<TipoChequeraLectivoSede> findAllByDisenho(Integer facultadId, Integer lectivoId,
                                                         Integer geograficaId) {
        if (geograficaId == 0) {
            return repository.findAllByFacultadIdAndLectivoId(facultadId, lectivoId);
        }
        return repository.findAllByFacultadIdAndLectivoIdAndGeograficaId(facultadId, lectivoId, geograficaId);
    }
}
