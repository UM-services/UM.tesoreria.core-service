package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorArticuloCompra;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetProveedorMovimientosAsignablesUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorArticuloCompraRepository;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoComprobanteGateway;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetProveedorMovimientosAsignablesUseCaseImpl implements GetProveedorMovimientosAsignablesUseCase {
    private final ProveedorMovimientoRepository repository;
    private final ProveedorMovimientoComprobanteGateway comprobanteGateway;
    private final ProveedorArticuloCompraRepository proveedorArticuloCompraRepository;

    @Override
    public List<ProveedorMovimiento> getProveedorMovimientosAsignables(
            Integer proveedorId, OffsetDateTime desde, OffsetDateTime hasta,
            Integer geograficaId, Boolean todos) {

        List<Integer> comprobanteIds = comprobanteGateway.findComprobanteIdsByTipoTransaccion(3);

        List<Long> proveedorMovimientoIds;
        if (geograficaId == 0) {
            List<ProveedorMovimiento> proveedorMovimientos = repository
                    .findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndFechaAnulacionIsNull(
                            proveedorId, desde, hasta, comprobanteIds);
            proveedorMovimientoIds = proveedorMovimientos.stream()
                    .map(ProveedorMovimiento::getProveedorMovimientoId)
                    .collect(Collectors.toList());
        } else {
            List<ProveedorMovimiento> proveedorMovimientos = repository
                    .findAllByProveedorIdAndFechaComprobanteBetweenAndComprobanteIdInAndGeograficaIdAndFechaAnulacionIsNull(
                            proveedorId, desde, hasta, comprobanteIds, geograficaId);
            proveedorMovimientoIds = proveedorMovimientos.stream()
                    .map(ProveedorMovimiento::getProveedorMovimientoId)
                    .collect(Collectors.toList());
        }

        List<ProveedorArticuloCompra> proveedorArticulos = proveedorArticuloCompraRepository
                .findAllByProveedorMovimientoIds(proveedorMovimientoIds, true);

        if (todos) {
            proveedorArticulos = proveedorArticulos.stream()
                    .filter(p -> p.getAsignado().compareTo(p.getPrecioFinal()) != 0)
                    .toList();
        }

        proveedorMovimientoIds = proveedorArticulos.stream()
                .map(ProveedorArticuloCompra::getProveedorMovimientoId)
                .collect(Collectors.toList());

        return repository.findAllByIdsSortedByFechaComprobanteDesc(proveedorMovimientoIds);
    }
}
