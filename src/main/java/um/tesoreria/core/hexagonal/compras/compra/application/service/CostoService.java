package um.tesoreria.core.hexagonal.compras.compra.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.AsientoConflictoException;
import um.tesoreria.core.hexagonal.compras.compra.domain.model.AsignacionCosto;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.AsientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.EntregaData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.LineaAsiento;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.MovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ProveedorArticuloData;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CostoService {

    private final CompraGateway gateway;

    @Transactional
    public Boolean addAsignacion(AsignacionCosto asignacion) {
        log.debug("Processing CostoService.addAsignacion");
        try {
            Long trackId = gateway.createTrack("Asignación Costo");

            AsientoData asiento = gateway.nextAsiento(
                    asignacion.getProveedorMovimiento().getFechaComprobante());
            Integer ordenContable = asiento.ordenContable();
            var fechaContable = asiento.fechaContable();
            try {
                gateway.deleteAsiento(fechaContable, ordenContable,
                        asignacion.getComprobante().getComprobanteId());
                gateway.flush();
            } catch (AsientoConflictoException e) {
                throw e;
            } catch (RuntimeException e) {
                log.debug("Error Ejercicio : {}", e.getMessage());
                return false;
            }
            gateway.createAsientoHeader(fechaContable, ordenContable, "Asignación Costos", trackId);

            String concepto = MessageFormat.format("{0} - {1}-{2} - Asignación de Costos",
                    asignacion.getComprobante().getDescripcion(),
                    String.format("%04d", asignacion.getProveedorMovimiento().getPrefijo()),
                    String.format("%08d", asignacion.getProveedorMovimiento().getNumeroComprobante()));
            BigDecimal importe = BigDecimal.valueOf(Math.abs(asignacion.getImporte().doubleValue()));

            gateway.createCuentaMovimiento(fechaContable, ordenContable, new LineaAsiento(
                    asignacion.getArticulo().getNumeroCuenta(),
                    asignacion.getComprobante().getDebita(),
                    asignacion.getComprobante().getComprobanteId(),
                    concepto,
                    importe,
                    asignacion.getProveedorMovimiento().getProveedorId(),
                    asignacion.getProveedorMovimiento().getProveedorMovimientoId(),
                    trackId));
            gateway.createCuentaMovimiento(fechaContable, ordenContable, new LineaAsiento(
                    asignacion.getUbicacionArticulo().getNumeroCuenta(),
                    (byte) (1 - asignacion.getComprobante().getDebita()),
                    asignacion.getComprobante().getComprobanteId(),
                    concepto,
                    importe,
                    asignacion.getProveedorMovimiento().getProveedorId(),
                    asignacion.getProveedorMovimiento().getProveedorMovimientoId(),
                    trackId));

            Long entregaId = gateway.createEntrega(
                    asignacion.getProveedorMovimiento().getFechaComprobante(),
                    asignacion.getUbicacionArticulo().getUbicacionId(),
                    fechaContable, ordenContable, "asignacion", trackId);

            gateway.createEntregaDetalle(entregaId,
                    asignacion.getProveedorArticulo().getArticuloId(),
                    asignacion.getProveedorArticulo().getProveedorMovimientoId(),
                    asignacion.getProveedorArticulo().getOrden(),
                    asignacion.getProveedorArticulo().getConcepto(),
                    asignacion.getImporte(), trackId);

            ProveedorArticuloData proveedorArticulo = gateway
                    .findProveedorArticulo(asignacion.getProveedorArticulo().getProveedorArticuloId())
                    .orElseThrow(() -> new IllegalStateException("ProveedorArticulo no encontrado"));
            BigDecimal actualAsignado = proveedorArticulo.asignado() == null
                    ? BigDecimal.ZERO : proveedorArticulo.asignado();
            BigDecimal nuevoAsignado = actualAsignado.add(asignacion.getImporte())
                    .setScale(2, RoundingMode.HALF_UP);
            gateway.updateProveedorArticulo(proveedorArticulo.proveedorArticuloId(), nuevoAsignado, null);

            gateway.createProveedorArticuloTrack(proveedorArticulo.proveedorMovimientoId(),
                    proveedorArticulo.proveedorArticuloId(), trackId, asignacion.getImporte());
        } catch (AsientoConflictoException e) {
            throw e;
        } catch (RuntimeException e) {
            log.debug("Error en addAsignacion - {}", e.getMessage());
            return false;
        }
        return true;
    }

    @Transactional
    public Boolean deleteDesignacion(Long entregaId) {
        Long trackId = null;
        try {
            EntregaData entrega = gateway.findEntrega(entregaId)
                    .orElseThrow(() -> new IllegalStateException("Entrega no encontrada"));
            trackId = entrega.trackId();
            for (CompraGateway.EntregaDetalleData detalle : gateway.findEntregaDetallesByEntrega(entregaId)) {
                if (detalle.proveedorArticuloId() != null) {
                    ProveedorArticuloData articulo = gateway
                            .findProveedorArticulo(detalle.proveedorArticuloId())
                            .orElseThrow(() -> new IllegalStateException("ProveedorArticulo no encontrado"));
                    BigDecimal actual = articulo.asignado() == null ? BigDecimal.ZERO : articulo.asignado();
                    BigDecimal asignado = actual.subtract(detalle.cantidad())
                            .setScale(2, RoundingMode.HALF_UP);
                    if (asignado.compareTo(BigDecimal.ZERO) < 0) {
                        asignado = BigDecimal.ZERO;
                    }
                    gateway.updateProveedorArticulo(articulo.proveedorArticuloId(), asignado, null);
                    gateway.deleteProveedorArticuloTrackByArticuloAndTrack(
                            articulo.proveedorArticuloId(), trackId);
                }
                gateway.deleteEntregaDetalle(detalle.entregaDetalleId());
            }
            gateway.deleteEntrega(entregaId);
            gateway.deleteAsiento(entrega.fechaContable(), entrega.ordenContable());
            if (trackId != null) {
                gateway.deleteTrack(trackId);
            }
        } catch (AsientoConflictoException e) {
            throw e;
        } catch (RuntimeException e) {
            log.debug("Error en deleteDesignacion : {}", e.getMessage());
            return false;
        }
        return true;
    }

    @Transactional
    public Boolean depurarGastosProveedor(Integer proveedorId, Integer geograficaId) {
        try {
            for (MovimientoData movimiento : gateway.findMovimientosByProveedor(proveedorId, geograficaId)) {
                for (ProveedorArticuloData articulo : gateway
                        .findProveedorArticulos(movimiento.proveedorMovimientoId(), false)) {
                    Byte directo = articulo.articuloDirecto();
                    if (directo != null && directo == 0
                            && articulo.entregado() != null
                            && articulo.entregado().compareTo(BigDecimal.ZERO) > 0) {
                        gateway.updateProveedorArticulo(articulo.proveedorArticuloId(), null, BigDecimal.ZERO);
                    }
                }
            }
        } catch (RuntimeException e) {
            log.debug("Error en depurarGastosProveedor - {}", e.getMessage());
            return false;
        }
        return true;
    }

    @Transactional
    public void recalcularAsignado(Long proveedorArticuloId) {
        ProveedorArticuloData articulo = gateway.findProveedorArticulo(proveedorArticuloId)
                .orElseThrow(() -> new IllegalStateException("ProveedorArticulo no encontrado"));
        BigDecimal asignado = BigDecimal.ZERO;
        for (CompraGateway.EntregaDetalleData detalle : gateway
                .findEntregaDetallesByMovimientoAndOrden(articulo.proveedorMovimientoId(),
                        articulo.orden())) {
            asignado = asignado.add(detalle.cantidad()).setScale(2, RoundingMode.HALF_UP);
        }
        gateway.updateProveedorArticulo(proveedorArticuloId, asignado, null);
    }
}
