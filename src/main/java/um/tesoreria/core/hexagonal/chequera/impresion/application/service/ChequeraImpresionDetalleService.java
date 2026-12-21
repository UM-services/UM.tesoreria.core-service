package um.tesoreria.core.hexagonal.chequera.impresion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.in.*;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChequeraImpresionDetalleService {

    private final SaveAllChequeraImpresionDetalleUseCase saveAllChequeraImpresionDetalleUseCase;
    private final GetAllChequeraImpresionDetalleByCabeceraIdUseCase getAllChequeraImpresionDetalleByCabeceraIdUseCase;
    private final DeleteAllChequeraImpresionDetalleByCabeceraIdsUseCase deleteAllChequeraImpresionDetalleByCabeceraIdsUseCase;
    private final GetAllChequeraImpresionDetalleByCabeceraIdsUseCase getAllChequeraImpresionDetalleByCabeceraIdsUseCase;

    public List<ChequeraImpresionDetalle> saveAll(List<ChequeraImpresionDetalle> detalles) {
        return saveAllChequeraImpresionDetalleUseCase.saveAllChequeraImpresionDetalle(detalles);
    }

    public List<ChequeraImpresionDetalle> findAllByCabeceraId(Long chequeraImpresionCabeceraId) {
        return getAllChequeraImpresionDetalleByCabeceraIdUseCase
                .getAllChequeraImpresionDetalleByCabeceraId(chequeraImpresionCabeceraId);
    }

    public List<ChequeraImpresionDetalle> findAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds) {
        return getAllChequeraImpresionDetalleByCabeceraIdsUseCase
                .getAllChequeraImpresionDetalleByCabeceraIds(chequeraImpresionCabeceraIds);
    }

    public void deleteAllByCabeceraIds(Collection<Long> chequeraImpresionCabeceraIds) {
        deleteAllChequeraImpresionDetalleByCabeceraIdsUseCase
                .deleteAllChequeraImpresionDetalleByCabeceraIds(chequeraImpresionCabeceraIds);
    }
}
