package um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.in.CreateCuentaMovimientoUseCase;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.ports.out.CuentaMovimientoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class CreateCuentaMovimientoUseCaseImpl implements CreateCuentaMovimientoUseCase {

    private final CuentaMovimientoRepository cuentaMovimientoRepository;

    @Override
    public CuentaMovimiento createCuentaMovimiento(CuentaMovimiento cuentaMovimiento) {
        return cuentaMovimientoRepository.save(cuentaMovimiento);
    }

    @Override
    public CuentaMovimiento createCuentaMovimientoCompleto(OffsetDateTime fechaContable, Integer ordenContable,
                                                           Integer item, BigDecimal numeroCuenta, Byte debita,
                                                           Integer comprobanteId, String concepto,
                                                           BigDecimal importe, Integer proveedorId,
                                                           Integer numeroAnulado, Integer version,
                                                           Long proveedorMovimientoId,
                                                           Long proveedorMovimientoIdOrdenPago, Byte apertura,
                                                           Long trackId) {
        return cuentaMovimientoRepository.save(CuentaMovimiento.builder()
                .fechaContable(fechaContable)
                .ordenContable(ordenContable)
                .item(item)
                .numeroCuenta(numeroCuenta)
                .debita(debita)
                .comprobanteId(comprobanteId)
                .concepto(concepto)
                .importe(importe)
                .proveedorId(proveedorId)
                .numeroAnulado(numeroAnulado)
                .version(version)
                .proveedorMovimientoId(proveedorMovimientoId)
                .proveedorMovimientoIdOrdenPago(proveedorMovimientoIdOrdenPago)
                .apertura(apertura)
                .trackId(trackId)
                .build());
    }

}
