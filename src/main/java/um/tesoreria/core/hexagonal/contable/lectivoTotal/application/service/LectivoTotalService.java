package um.tesoreria.core.hexagonal.contable.lectivoTotal.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.application.exception.LectivoTotalException;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.in.LectivoTotalUseCase;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.ports.out.LectivoTotalRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LectivoTotalService implements LectivoTotalUseCase {

    private final LectivoTotalRepository repository;

    @Override
    public List<LectivoTotal> findAllByFacultadId(Integer facultadId) {
        return repository.findAllByFacultadId(facultadId);
    }

    @Override
    public List<LectivoTotal> findAllByLectivo(Integer facultadId, Integer lectivoId) {
        return repository.findAllByFacultadIdAndLectivoId(facultadId, lectivoId);
    }

    @Override
    public List<LectivoTotal> findAllByTipo(Integer facultadId, Integer lectivoId, Integer tipoChequeraId) {
        return repository.findAllByFacultadIdAndLectivoIdAndTipoChequeraId(facultadId, lectivoId, tipoChequeraId);
    }

    @Override
    public LectivoTotal findByProducto(Integer facultadId, Integer lectivoId, Integer tipoChequeraId,
                                       Integer productoId) {
        return repository.findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoId(facultadId, lectivoId,
                        tipoChequeraId, productoId)
                .orElseThrow(() -> new LectivoTotalException(facultadId, lectivoId, tipoChequeraId, productoId));
    }

}
