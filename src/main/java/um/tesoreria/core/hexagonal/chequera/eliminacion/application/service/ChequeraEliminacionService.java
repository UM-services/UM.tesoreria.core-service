package um.tesoreria.core.hexagonal.chequera.eliminacion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.DesasignarChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.EliminarChequeraUseCase;

@Service
@RequiredArgsConstructor
public class ChequeraEliminacionService {

    private final EliminarChequeraUseCase eliminarChequeraUseCase;
    private final DesasignarChequeraUseCase desasignarChequeraUseCase;

    public void eliminar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, String usuarioId) {
        eliminarChequeraUseCase.eliminar(facultadId, tipoChequeraId, chequeraSerieId, usuarioId);
    }

    public void desasignar(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        desasignarChequeraUseCase.desasignar(facultadId, tipoChequeraId, chequeraSerieId);
    }

}
