package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.*;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.GetOrdenPagoDetalleUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoContableGateway;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoReferenciaGateway;

import java.time.OffsetDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetOrdenPagoDetalleUseCaseImpl implements GetOrdenPagoDetalleUseCase {

    private final OrdenPagoReferenciaGateway referenciaGateway;
    private final OrdenPagoContableGateway contableGateway;

    @Override
    public OrdenPagoDetalle getDetalle(Long proveedorMovimientoId) {
        OrdenPagoMovimiento ordenPago = referenciaGateway.getMovimientoById(proveedorMovimientoId);
        List<OrdenPagoPago> pagos = referenciaGateway.findPagosByPagoId(proveedorMovimientoId);

        List<OrdenPagoDetalleFactura> facturas = new ArrayList<>();
        List<Long> facturaIds = new ArrayList<>();
        Set<String> asientos = new LinkedHashSet<>();
        for (OrdenPagoPago pago : pagos) {
            OrdenPagoMovimiento factura = referenciaGateway
                    .getMovimientoById(pago.proveedorMovimientoIdFactura());
            facturaIds.add(factura.getProveedorMovimientoId());
            facturas.add(new OrdenPagoDetalleFactura(
                    factura.getProveedorMovimientoId(),
                    factura.getComprobanteId(),
                    factura.getPrefijo(),
                    factura.getNumeroComprobante(),
                    factura.getImporte(),
                    factura.getCancelado(),
                    pago.importeAplicado(),
                    pago.trazaContable(),
                    factura.getFechaContable(),
                    factura.getOrdenContable()));
            if (factura.getFechaContable() != null && factura.getOrdenContable() != null
                    && factura.getOrdenContable() > 0) {
                asientos.add(clave(factura.getFechaContable(), factura.getOrdenContable()));
            }
        }

        List<OrdenPagoEntregaAsignacion> asignaciones = facturaIds.isEmpty()
                ? List.of()
                : referenciaGateway.findAsignacionesByProveedorMovimientoIds(facturaIds);
        for (OrdenPagoEntregaAsignacion asignacion : asignaciones) {
            var entrega = asignacion.entrega();
            if (entrega.fechaContable() != null && entrega.ordenContable() != null && entrega.ordenContable() > 0) {
                asientos.add(clave(entrega.fechaContable(), entrega.ordenContable()));
            }
        }

        List<OrdenPagoProveedorValor> proveedorValores =
                referenciaGateway.findProveedorValoresByMovimientoId(proveedorMovimientoId);
        List<Long> valorMovimientoIds = proveedorValores.stream()
                .map(OrdenPagoProveedorValor::valorMovimientoId)
                .filter(Objects::nonNull)
                .toList();
        Map<Long, OrdenPagoValorMovimiento> valoresById = referenciaGateway
                .findValorMovimientosByIds(valorMovimientoIds).stream()
                .collect(Collectors.toMap(OrdenPagoValorMovimiento::getValorMovimientoId, Function.identity(),
                        (a, b) -> a));

        List<OrdenPagoDetalleValor> valores = new ArrayList<>();
        for (OrdenPagoProveedorValor proveedorValor : proveedorValores) {
            OrdenPagoValorMovimiento valorMovimiento = valoresById.get(proveedorValor.valorMovimientoId());
            if (valorMovimiento == null) {
                continue;
            }
            String concepto = referenciaGateway.findValorById(valorMovimiento.getValorId())
                    .map(OrdenPagoTipoValor::concepto)
                    .orElse(null);
            valores.add(new OrdenPagoDetalleValor(
                    valorMovimiento.getValorMovimientoId(),
                    valorMovimiento.getValorId(),
                    concepto,
                    valorMovimiento.getNumero(),
                    valorMovimiento.getFechaEmision(),
                    valorMovimiento.getImporte(),
                    valorMovimiento.getEstado(),
                    valorMovimiento.getFechaContable(),
                    valorMovimiento.getOrdenContable()));
            if (valorMovimiento.getFechaContable() != null && valorMovimiento.getOrdenContable() != null
                    && valorMovimiento.getOrdenContable() > 0) {
                asientos.add(clave(valorMovimiento.getFechaContable(), valorMovimiento.getOrdenContable()));
            }
        }

        List<OrdenPagoDetalleLinea> traza = new ArrayList<>();
        for (String asiento : asientos) {
            String[] partes = asiento.split("\\|");
            OffsetDateTime fecha = OffsetDateTime.parse(partes[0]);
            Integer orden = Integer.valueOf(partes[1]);
            for (OrdenPagoCuentaMovimiento cuentaMovimiento : contableGateway.findLineasAsiento(fecha, orden)) {
                traza.add(new OrdenPagoDetalleLinea(
                        cuentaMovimiento.getFechaContable(),
                        cuentaMovimiento.getOrdenContable(),
                        cuentaMovimiento.getItem(),
                        cuentaMovimiento.getNumeroCuenta(),
                        cuentaMovimiento.getDebita(),
                        cuentaMovimiento.getImporte(),
                        cuentaMovimiento.getComprobanteId(),
                        cuentaMovimiento.getConcepto()));
            }
        }
        traza.sort(Comparator
                .comparing(OrdenPagoDetalleLinea::fechaContable)
                .thenComparing(OrdenPagoDetalleLinea::ordenContable)
                .thenComparing(OrdenPagoDetalleLinea::item));

        return new OrdenPagoDetalle(
                ordenPago.getProveedorMovimientoId(),
                ordenPago.getProveedorId(),
                ordenPago.getNombreBeneficiario(),
                ordenPago.getComprobanteId(),
                ordenPago.getPrefijo(),
                ordenPago.getNumeroComprobante(),
                ordenPago.getFechaComprobante(),
                ordenPago.getFechaVencimiento(),
                ordenPago.getImporte(),
                ordenPago.getCancelado(),
                ordenPago.getConcepto(),
                ordenPago.getConCargo(),
                ordenPago.getSolicitaFactura(),
                ordenPago.getGeograficaId(),
                ordenPago.getFechaContable(),
                ordenPago.getOrdenContable(),
                facturas,
                valores,
                traza);
    }

    private String clave(OffsetDateTime fecha, Integer orden) {
        return fecha + "|" + orden;
    }
}
