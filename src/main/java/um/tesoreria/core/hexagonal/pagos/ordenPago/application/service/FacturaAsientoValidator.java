package um.tesoreria.core.hexagonal.pagos.ordenPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asiento.application.exception.AsientoException;
import um.tesoreria.core.hexagonal.contable.asiento.application.service.AsientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoEntrega;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoFactura;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.List;
import java.util.Objects;

/**
 * Verifica que un puntero contable de factura o de asignación de costos apunte a un asiento real
 * y propio. Sirve para detectar punteros colgantes o pisados antes de crear una OP o reconstruir
 * una traza: si el puntero no contiene las líneas del documento, no se confía en él.
 */
@Component
@RequiredArgsConstructor
public class FacturaAsientoValidator {

    private final AsientoService asientoService;
    private final CuentaMovimientoService cuentaMovimientoService;

    /**
     * Una factura ya contabilizada debe tener cabecera y, entre sus líneas, la contrapartida de
     * la cuenta del proveedor por el importe y sentido del comprobante. Las líneas de una
     * asignación de costos (gasto contra gasto) no cuentan como asiento de factura.
     */
    public boolean esValida(ContextoFactura factura) {
        if (factura.ordenContable() == null || factura.ordenContable() <= 0) {
            return true;
        }
        List<CuentaMovimiento> lineas = lineasDeAsiento(factura.fechaContable(), factura.ordenContable());
        if (lineas.isEmpty() || factura.numeroCuentaProveedor() == null || factura.importe() == null) {
            return false;
        }
        if (lineas.stream().anyMatch(this::esAsignacion)
                || lineas.stream().anyMatch(linea -> Long.valueOf(0L).equals(linea.getProveedorMovimientoId()))) {
            return false;
        }
        return lineas.stream().anyMatch(linea ->
                mismaCuenta(linea.getNumeroCuenta(), factura.numeroCuentaProveedor())
                        && Objects.equals(linea.getDebita(), factura.debita())
                        && mismoImporte(linea.getImporte(), factura.importe()));
    }

    /**
     * Una entrega con asiento propio debe tener cabecera y dos líneas por detalle (artículo +
     * ubicación) que sumen el total de los detalles. Un asiento manual ({@code pm = 0}) o con
     * otro importe/cantidad de líneas en la misma fecha/orden no vale como asignación.
     */
    public boolean esValida(ContextoEntrega entrega) {
        if (entrega.ordenContable() == null || entrega.ordenContable() <= 0) {
            return true;
        }
        List<CuentaMovimiento> lineas = lineasDeAsiento(entrega.fechaContable(), entrega.ordenContable());
        if (lineas.isEmpty() || entrega.detalles() == null || entrega.detalles().isEmpty()) {
            return false;
        }
        if (lineas.size() != 2 * entrega.detalles().size()) {
            return false;
        }
        if (lineas.stream().anyMatch(linea -> Long.valueOf(0L).equals(linea.getProveedorMovimientoId()))) {
            return false;
        }
        BigDecimal totalDetalles = entrega.detalles().stream()
                .map(detalle -> valorAbsoluto(detalle.cantidad()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalDebe = lineas.stream()
                .filter(linea -> Byte.valueOf((byte) 1).equals(linea.getDebita()))
                .map(linea -> valorAbsoluto(linea.getImporte()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalHaber = lineas.stream()
                .filter(linea -> Byte.valueOf((byte) 0).equals(linea.getDebita()))
                .map(linea -> valorAbsoluto(linea.getImporte()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (totalDebe.compareTo(totalDetalles) != 0 || totalHaber.compareTo(totalDetalles) != 0) {
            return false;
        }
        List<CuentaMovimiento> restantes = new java.util.ArrayList<>(lineas);
        byte debita = entrega.debita() == null ? 0 : entrega.debita();
        for (var detalle : entrega.detalles()) {
            BigDecimal importe = valorAbsoluto(detalle.cantidad());
            if (!consumir(restantes, detalle.numeroCuentaArticulo(), debita, importe)
                    || !consumir(restantes, detalle.numeroCuentaUbicacion(), (byte) (1 - debita), importe)) {
                return false;
            }
        }
        return restantes.isEmpty();
    }

    private boolean consumir(List<CuentaMovimiento> lineas, BigDecimal cuenta, byte debita, BigDecimal importe) {
        if (cuenta == null || cuenta.signum() == 0) {
            return lineas.stream().anyMatch(linea -> Objects.equals(linea.getDebita(), debita)
                    && mismoImporte(linea.getImporte(), importe));
        }
        for (int i = 0; i < lineas.size(); i++) {
            CuentaMovimiento linea = lineas.get(i);
            if (mismaCuenta(linea.getNumeroCuenta(), cuenta)
                    && Objects.equals(linea.getDebita(), debita)
                    && mismoImporte(linea.getImporte(), importe)) {
                lineas.remove(i);
                return true;
            }
        }
        return false;
    }

    private List<CuentaMovimiento> lineasDeAsiento(java.time.OffsetDateTime fecha, Integer orden) {
        if (fecha == null) {
            return List.of();
        }
        try {
            asientoService.findByAsiento(fecha, orden);
        } catch (AsientoException e) {
            return List.of();
        }
        List<CuentaMovimiento> lineas = cuentaMovimientoService.findAllByAsiento(fecha, orden, 0, 2);
        return lineas == null ? List.of() : lineas;
    }

    private boolean esAsignacion(CuentaMovimiento linea) {
        String concepto = linea.getConcepto();
        if (concepto == null) {
            return false;
        }
        String normalizado = Normalizer.normalize(concepto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
        return normalizado.contains("asignacion de costos");
    }

    private boolean mismaCuenta(BigDecimal una, BigDecimal otra) {
        return una != null && otra != null && una.compareTo(otra) == 0;
    }

    private boolean mismoImporte(BigDecimal uno, BigDecimal otro) {
        return valorAbsoluto(uno).compareTo(valorAbsoluto(otro)) == 0;
    }

    private BigDecimal valorAbsoluto(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor.abs();
    }

}
