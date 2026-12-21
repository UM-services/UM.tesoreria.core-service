package um.tesoreria.core.hexagonal.compras.facturaPendiente.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.facturaPendiente.domain.model.FacturaPendiente;
import um.tesoreria.core.hexagonal.compras.facturaPendiente.domain.ports.out.FacturaPendienteRepository;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.ports.in.GetProveedoresDatosFacturaPendienteUseCase;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.ports.in.GetFacturaPendienteMovimientosUseCase;
import um.tesoreria.core.hexagonal.comprobante.domain.ports.in.GetAllComprobantesUseCase;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.ports.in.GetProveedorPagosByFacturasUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class JpaFacturaPendienteRepositoryAdapter implements FacturaPendienteRepository {

    private final GetFacturaPendienteMovimientosUseCase getFacturaPendienteMovimientosUseCase;
    private final GetProveedoresDatosFacturaPendienteUseCase getProveedoresDatosFacturaPendienteUseCase;
    private final GetAllComprobantesUseCase getAllComprobantesUseCase;
    private final GetProveedorPagosByFacturasUseCase getProveedorPagosByFacturasUseCase;

    private record Fila(Integer proveedorId, OffsetDateTime fechaComprobante, FacturaPendiente factura) {
    }

    @Override
    public List<FacturaPendiente> findFacturasPendientes(OffsetDateTime fechaDesde, OffsetDateTime fechaHasta) {
        var movimientos = getFacturaPendienteMovimientosUseCase.getFacturaPendienteMovimientos(fechaDesde, fechaHasta);
        if (movimientos.isEmpty()) {
            return List.of();
        }

        Map<Integer, String> razones = new HashMap<>();
        Map<Integer, String> cuits = new HashMap<>();
        Map<Integer, String> cbus = new HashMap<>();
        List<Integer> proveedorIds = new ArrayList<>();
        for (var movimiento : movimientos) {
            if (movimiento.proveedorId() != null && !razones.containsKey(movimiento.proveedorId())) {
                proveedorIds.add(movimiento.proveedorId());
            }
        }
        for (var proveedor : getProveedoresDatosFacturaPendienteUseCase.getDatosByProveedorIds(proveedorIds)) {
            razones.put(proveedor.proveedorId(), proveedor.razonSocial());
            cuits.put(proveedor.proveedorId(), proveedor.cuit());
            cbus.put(proveedor.proveedorId(), proveedor.cbu());
        }

        Map<Integer, String> descripciones = new HashMap<>();
        Map<Integer, Byte> debitas = new HashMap<>();
        for (var comprobante : getAllComprobantesUseCase.getAllComprobantes()) {
            descripciones.put(comprobante.getComprobanteId(), comprobante.getDescripcion());
            debitas.put(comprobante.getComprobanteId(), comprobante.getDebita());
        }

        var visibles = movimientos.stream()
                .filter(m -> m.proveedorId() != null && razones.containsKey(m.proveedorId()))
                .filter(m -> m.comprobanteId() != null && descripciones.containsKey(m.comprobanteId()))
                .toList();
        if (visibles.isEmpty()) {
            return List.of();
        }

        Map<Long, BigDecimal> pagadoPorFactura = new HashMap<>();
        for (var pago : getProveedorPagosByFacturasUseCase.getProveedorPagosByFacturas(
                visibles.stream().map(m -> m.proveedorMovimientoId()).toList(), fechaHasta)) {
            if (pago.proveedorMovimientoIdFactura() != null && pago.importeAplicado() != null) {
                pagadoPorFactura.merge(pago.proveedorMovimientoIdFactura(), pago.importeAplicado(), BigDecimal::add);
            }
        }

        List<Fila> filas = new ArrayList<>();
        for (var movimiento : visibles) {
            var factura = FacturaPendiente.builder()
                    .proveedorMovimientoId(movimiento.proveedorMovimientoId())
                    .razonSocial(razones.get(movimiento.proveedorId()))
                    .cuit(cuits.get(movimiento.proveedorId()))
                    .cbu(cbus.get(movimiento.proveedorId()))
                    .fechaComprobante(movimiento.fechaComprobante())
                    .fechaVencimiento(movimiento.fechaVencimiento())
                    .observaciones(movimiento.concepto())
                    .comprobante(descripciones.get(movimiento.comprobanteId()))
                    .debita(debitas.get(movimiento.comprobanteId()))
                    .prefijo(movimiento.prefijo())
                    .numeroComprobante(movimiento.numeroComprobante())
                    .importeFactura(movimiento.importe())
                    .importePagado(pagadoPorFactura.get(movimiento.proveedorMovimientoId()))
                    .build();
            filas.add(new Fila(movimiento.proveedorId(), movimiento.fechaComprobante(), factura));
        }
        filas.sort(Comparator.comparing(Fila::proveedorId, Comparator.nullsFirst(Integer::compareTo))
                .thenComparing(Fila::fechaComprobante, Comparator.nullsFirst(OffsetDateTime::compareTo)));
        return filas.stream().map(Fila::factura).toList();
    }

}
