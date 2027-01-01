package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoDetalleView;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.GetOrdenPagoDetalleViewByStringsUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoDetalleViewRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetOrdenPagoDetalleViewByStringsUseCaseImpl implements GetOrdenPagoDetalleViewByStringsUseCase {

    private final OrdenPagoDetalleViewRepository repository;

    @Override
    public List<OrdenPagoDetalleView> findAllByStrings(List<String> conditions) {
        return repository.findAllByStrings(conditions);
    }

}
