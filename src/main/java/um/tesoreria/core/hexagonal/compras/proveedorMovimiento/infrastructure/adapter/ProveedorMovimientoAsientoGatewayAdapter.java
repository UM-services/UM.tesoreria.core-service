package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.MovimientoAsientoCuenta;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.out.ProveedorMovimientoAsientoGateway;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByAsientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.FindAllByProveedorMovimientoIdUseCase;

import java.time.OffsetDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ProveedorMovimientoAsientoGatewayAdapter implements ProveedorMovimientoAsientoGateway {

    private final FindAllByProveedorMovimientoIdUseCase findAllByProveedorMovimientoIdUseCase;
    private final FindAllByAsientoUseCase findAllByAsientoUseCase;

    @Override
    public List<MovimientoAsientoCuenta> findMovimientosByProveedorMovimientoId(Long proveedorMovimientoId) {
        return findAllByProveedorMovimientoIdUseCase.findAllByProveedorMovimientoId(proveedorMovimientoId).stream()
                .map(movimiento -> MovimientoAsientoCuenta.builder()
                        .numeroCuenta(movimiento.getNumeroCuenta())
                        .cuentaNombre(movimiento.getCuenta() != null ? movimiento.getCuenta().getNombre() : null)
                        .debita(movimiento.getDebita())
                        .importe(movimiento.getImporte())
                        .build())
                .toList();
    }

    @Override
    public List<MovimientoAsientoCuenta> findMovimientosByAsiento(OffsetDateTime fechaContable, Integer ordenContable,
                                                                  int itemDesde, int tipo) {
        return findAllByAsientoUseCase.findAllByAsiento(fechaContable, ordenContable, itemDesde, tipo).stream()
                .map(movimiento -> MovimientoAsientoCuenta.builder()
                        .numeroCuenta(movimiento.getNumeroCuenta())
                        .cuentaNombre(movimiento.getCuenta() != null ? movimiento.getCuenta().getNombre() : null)
                        .debita(movimiento.getDebita())
                        .importe(movimiento.getImporte())
                        .build())
                .toList();
    }

}
