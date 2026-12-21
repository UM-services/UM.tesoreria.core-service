package um.tesoreria.core.hexagonal.chequera.eliminacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.model.ChequeraEliminada;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.in.CreateChequeraEliminadaUseCase;
import um.tesoreria.core.hexagonal.chequera.eliminacion.domain.ports.out.ChequeraEliminadaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class CreateChequeraEliminadaUseCaseImpl implements CreateChequeraEliminadaUseCase {

    private final ChequeraEliminadaRepository repository;

    @Override
    public ChequeraEliminada createChequeraEliminada(ChequeraEliminada chequeraEliminada) {
        return repository.save(chequeraEliminada);
    }

    @Override
    public ChequeraEliminada createChequeraEliminada(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                                     BigDecimal personaId, Integer documentoId, Integer lectivoId,
                                                     Integer arancelTipoId, Integer cursoId, Byte asentado,
                                                     Integer geograficaId, OffsetDateTime fecha, Integer cuotasPagadas,
                                                     String observaciones, Integer alternativaId, Byte algoPagado,
                                                     Integer tipoImpresionId, String usuarioId) {
        return repository.save(new ChequeraEliminada(null, facultadId, tipoChequeraId, chequeraSerieId,
                personaId, documentoId, lectivoId, arancelTipoId, cursoId, asentado, geograficaId, fecha,
                cuotasPagadas == null ? 0 : cuotasPagadas, observaciones, alternativaId,
                algoPagado == null ? 0 : algoPagado, tipoImpresionId, usuarioId));
    }

}
