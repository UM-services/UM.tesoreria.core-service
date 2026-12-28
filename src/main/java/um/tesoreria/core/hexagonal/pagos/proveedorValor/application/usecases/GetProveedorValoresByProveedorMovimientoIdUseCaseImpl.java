package um.tesoreria.core.hexagonal.pagos.proveedorValor.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.in.GetProveedorValoresByProveedorMovimientoIdUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ProveedorValorRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.ports.out.ValorMovimientoOrdenPort;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class GetProveedorValoresByProveedorMovimientoIdUseCaseImpl
        implements GetProveedorValoresByProveedorMovimientoIdUseCase {

    private final ProveedorValorRepository proveedorValorRepository;
    private final ValorMovimientoOrdenPort valorMovimientoOrdenPort;

    @Override
    public List<ProveedorValor> getProveedorValores(Long proveedorMovimientoId) {
        List<ProveedorValor> valores = proveedorValorRepository.findAllByProveedorMovimientoId(proveedorMovimientoId);
        if (valores.size() < 2) {
            return valores;
        }
        List<Long> ids = valores.stream()
                .map(ProveedorValor::valorMovimientoId)
                .filter(Objects::nonNull)
                .toList();
        Map<Long, ValorMovimientoOrdenPort.ValorOrden> orden = valorMovimientoOrdenPort
                .findOrdenByValorMovimientoIds(ids);
        Comparator<ValorMovimientoOrdenPort.ValorOrden> porValorYNumero = Comparator
                .comparing(ValorMovimientoOrdenPort.ValorOrden::valorId,
                        Comparator.nullsFirst(Comparator.naturalOrder()))
                .thenComparing(ValorMovimientoOrdenPort.ValorOrden::numero,
                        Comparator.nullsFirst(Comparator.naturalOrder()));
        Comparator<ProveedorValor> porOrden = Comparator.comparing(
                pv -> orden.get(pv.valorMovimientoId()),
                Comparator.nullsFirst(porValorYNumero));
        return valores.stream().sorted(porOrden).toList();
    }
}
