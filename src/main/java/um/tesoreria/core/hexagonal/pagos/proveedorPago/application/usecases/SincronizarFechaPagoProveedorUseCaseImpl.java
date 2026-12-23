package um.tesoreria.core.hexagonal.pagos.proveedorPago.application.usecases;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPagoDesincronizado;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.SincronizarFechaPagoProveedorUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoRepository;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.out.ProveedorPagoSincronizacionQueryPort;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
@RequiredArgsConstructor
public class SincronizarFechaPagoProveedorUseCaseImpl implements SincronizarFechaPagoProveedorUseCase {

    private final ProveedorPagoSincronizacionQueryPort queryPort;
    private final ProveedorPagoRepository repository;

    @Override
    @Transactional
    public int sincronizarFechaPago() {
        List<ProveedorPagoDesincronizado> desincronizados = queryPort.findDesincronizados();
        if (desincronizados.isEmpty()) {
            return 0;
        }
        Map<Long, OffsetDateTime> fechas = new LinkedHashMap<>();
        desincronizados.forEach(item -> fechas.putIfAbsent(item.proveedorPagoId(), item.fechaEmision()));

        List<ProveedorPago> pagos = repository.findAllByIdIn(new ArrayList<>(fechas.keySet()));
        int actualizados = 0;
        for (ProveedorPago pago : pagos) {
            OffsetDateTime fechaEmision = fechas.get(pago.proveedorPagoId());
            if (fechaEmision == null || fechaEmision.equals(pago.fechaPago())) {
                continue;
            }
            ProveedorPago cambio = new ProveedorPago(pago.proveedorPagoId(),
                    pago.proveedorMovimientoIdPago(), pago.proveedorMovimientoIdFactura(),
                    pago.importeAplicado(), fechaEmision, pago.trazaContable(),
                    pago.created(), pago.updated());
            repository.save(cambio);
            actualizados++;
        }
        if (actualizados > 0) {
            log.info("Sincronización de fecha_pago: {} comprobante(s) actualizados", actualizados);
        }
        return actualizados;
    }
}
