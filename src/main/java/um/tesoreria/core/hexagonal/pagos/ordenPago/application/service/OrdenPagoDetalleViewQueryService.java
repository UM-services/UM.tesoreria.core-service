package um.tesoreria.core.hexagonal.pagos.ordenPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.GetOrdenPagoDetalleViewByStringsUseCase;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrdenPagoDetalleViewQueryService {

    private final GetOrdenPagoDetalleViewByStringsUseCase useCase;

    public List<OrdenPagoDetalleView> findAllByStrings(List<String> conditions) {
        return useCase.findAllByStrings(conditions);
    }

}
