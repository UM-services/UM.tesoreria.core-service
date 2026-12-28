package um.tesoreria.core.hexagonal.chequera.tipoChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraFacultadLectivoGeograficaCantidadRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCaseImpl
        implements GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCase {

    private final TipoChequeraFacultadLectivoGeograficaCantidadRepository repository;

    @Override
    public List<TipoChequeraFacultadLectivoGeograficaCantidad> findAllBySede(Integer facultadId, Integer lectivoId,
                                                                             Integer geograficaId) {
        return repository.findAllByFacultadIdAndLectivoIdAndGeograficaId(facultadId, lectivoId, geograficaId);
    }

}
