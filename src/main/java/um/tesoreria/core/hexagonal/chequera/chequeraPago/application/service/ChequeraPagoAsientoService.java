package um.tesoreria.core.hexagonal.chequera.chequeraPago.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.ports.in.ChequeraPagoAsientoUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChequeraPagoAsientoService {

    private final ChequeraPagoAsientoUseCase useCase;

    public List<ChequeraPagoAsiento> findAllByTipoPagoIdAndFecha(Integer tipoPagoId, OffsetDateTime fecha) {
        return useCase.findAllByTipoPagoIdAndFecha(tipoPagoId, fecha);
    }

    @Transactional
    public void deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId(Integer facultadId, Integer tipoChequeraId,
                                                                        Long chequeraSerieId) {
        useCase.deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId);
    }

}
