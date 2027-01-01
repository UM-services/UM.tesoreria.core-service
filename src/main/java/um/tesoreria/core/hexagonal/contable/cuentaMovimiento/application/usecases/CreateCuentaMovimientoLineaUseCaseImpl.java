package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoLineaUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoRepository;

@Component
@RequiredArgsConstructor
public class CreateCuentaMovimientoLineaUseCaseImpl implements CreateCuentaMovimientoLineaUseCase {

    private final CuentaMovimientoRepository repository;

    @Override
    public Long createLinea(Linea linea) {
        CuentaMovimiento saved = repository.save(CuentaMovimiento.builder()
                .fechaContable(linea.fechaContable())
                .ordenContable(linea.ordenContable())
                .item(linea.item())
                .numeroCuenta(linea.numeroCuenta())
                .debita(linea.debita())
                .comprobanteId(linea.comprobanteId())
                .concepto(linea.concepto())
                .importe(linea.importe())
                .proveedorId(linea.proveedorId())
                .proveedorMovimientoId(linea.proveedorMovimientoId())
                .trackId(linea.trackId())
                .build());
        return saved.getCuentaMovimientoId();
    }
}
