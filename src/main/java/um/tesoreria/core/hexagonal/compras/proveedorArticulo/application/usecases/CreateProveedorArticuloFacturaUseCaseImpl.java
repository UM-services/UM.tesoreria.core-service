package um.tesoreria.core.hexagonal.compras.proveedorArticulo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.model.ProveedorArticulo;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.CreateProveedorArticuloFacturaUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorArticulo.domain.ports.in.SaveProveedorArticuloUseCase;

@Component
@RequiredArgsConstructor
public class CreateProveedorArticuloFacturaUseCaseImpl implements CreateProveedorArticuloFacturaUseCase {

    private final SaveProveedorArticuloUseCase saveProveedorArticuloUseCase;

    @Override
    public void create(Request request) {
        saveProveedorArticuloUseCase.save(ProveedorArticulo.builder()
                .proveedorMovimientoId(request.proveedorMovimientoId())
                .orden(request.orden())
                .articuloId(request.articuloId())
                .cantidad(request.cantidad())
                .concepto(request.concepto())
                .precioUnitario(request.precioUnitario())
                .precioFinal(request.precioFinal())
                .entregado(request.entregado())
                .asignado(request.asignado())
                .build());
    }
}
