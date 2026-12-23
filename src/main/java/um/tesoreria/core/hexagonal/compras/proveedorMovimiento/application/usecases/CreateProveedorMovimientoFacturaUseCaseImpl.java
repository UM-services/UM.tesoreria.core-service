package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.CreateProveedorMovimientoFacturaUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.CreateProveedorMovimientoUseCase;

@Component
@RequiredArgsConstructor
public class CreateProveedorMovimientoFacturaUseCaseImpl implements CreateProveedorMovimientoFacturaUseCase {

    private final CreateProveedorMovimientoUseCase createProveedorMovimientoUseCase;

    @Override
    public ProveedorMovimiento create(Request request) {
        return createProveedorMovimientoUseCase.createProveedorMovimiento(ProveedorMovimiento.builder()
                .proveedorId(request.proveedorId())
                .nombreBeneficiario(request.nombreBeneficiario())
                .comprobanteId(request.comprobanteId())
                .fechaComprobante(request.fechaComprobante())
                .fechaVencimiento(request.fechaVencimiento())
                .prefijo(request.prefijo())
                .numeroComprobante(request.numeroComprobante())
                .netoSinDescuento(request.netoSinDescuento())
                .descuento(request.descuento())
                .neto(request.neto())
                .importe(request.importe())
                .cancelado(request.cancelado())
                .fechaContable(request.fechaContable())
                .ordenContable(request.ordenContable())
                .concepto(request.concepto())
                .conCargo(request.conCargo())
                .solicitaFactura(request.solicitaFactura())
                .geograficaId(request.geograficaId())
                .build());
    }
}
