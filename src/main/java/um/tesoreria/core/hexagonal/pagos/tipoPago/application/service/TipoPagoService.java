package um.tesoreria.core.hexagonal.pagos.tipoPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.model.TipoPago;
import um.tesoreria.core.hexagonal.pagos.tipoPago.domain.ports.in.GetAllTipoPagoUseCase;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TipoPagoService {

    private final GetAllTipoPagoUseCase getAllTipoPagoUseCase;

    public List<TipoPago> findAll() {
        return getAllTipoPagoUseCase.getAllTipoPago();
    }
}
