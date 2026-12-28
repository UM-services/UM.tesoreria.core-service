package um.tesoreria.core.hexagonal.chequera.tipoChequera.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TipoChequeraFacultadLectivoGeograficaCantidadQueryService {

    private final GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCase useCase;

    public List<TipoChequeraFacultadLectivoGeograficaCantidad> findAllBySede(Integer facultadId, Integer lectivoId,
                                                                             Integer geograficaId) {
        return useCase.findAllBySede(facultadId, lectivoId, geograficaId);
    }

}
