package um.tesoreria.core.hexagonal.pagos.ordenPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.application.service.CuentaMovimientoService;
import um.tesoreria.core.hexagonal.contable.cuentaMovimiento.domain.model.CuentaMovimiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.AsientoPropuesto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.AsientoPropuestoBuilder;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ContextoGasto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.LineaPropuesta;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrdenPagoContexto;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.OrigenAsiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ReconstruccionAccion;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ReconstruccionAsiento;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.ReconstruccionPlan;
import um.tesoreria.core.hexagonal.pagos.proveedorPago.application.service.ProveedorPagoService;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Compara la traza contable propuesta por el motor con las líneas que hoy existen en cada
 * asiento y arma el plan de reconstrucción. No escribe nada: lo usan el preview (dry-run)
 * y la reconstrucción.
 *
 * <p>Reglas:</p>
 * <ul>
 *   <li>Sólo se consideran propias las líneas cuyo {@code comprobanteId} pertenece a alguno de
 *       los orígenes del asiento; las demás (de otros comprobantes del mismo asiento) nunca se
 *       marcan para borrar.</li>
 *   <li>Si un asiento se comparte con otros comprobantes y hay cambios, el plan exige
 *       confirmación explícita ({@code requiereForzar}).</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class TrazaContableCalculator {

    private static final Integer COMPROBANTE_COSTOS = 1;

    private final ProveedorMovimientoService proveedorMovimientoService;
    private final OrdenPagoPreparador ordenPagoPreparador;
    private final CuentaMovimientoService cuentaMovimientoService;
    private final ProveedorPagoService proveedorPagoService;

    public ReconstruccionPlan calcular(Long proveedorMovimientoId) {
        ProveedorMovimiento ordenPago = proveedorMovimientoService.findByProveedorMovimientoId(proveedorMovimientoId);
        List<AsientoPropuesto> propuestos = propuestasDe(ordenPago);
        Set<Long> facturasPago = facturasDePago(ordenPago.getProveedorMovimientoId());
        List<ReconstruccionAsiento> asientos = new ArrayList<>();
        boolean requiereForzar = false;
        int crear = 0;
        int actualizar = 0;
        int sinCambios = 0;
        for (AsientoPropuesto propuesto : propuestos) {
            ReconstruccionAsiento asiento = comparar(propuesto, ordenPago, facturasPago);
            asientos.add(asiento);
            switch (asiento.accion()) {
                case CREAR -> crear++;
                case ACTUALIZAR -> actualizar++;
                default -> sinCambios++;
            }
            if (asiento.accion() == ReconstruccionAccion.ACTUALIZAR && asiento.compartido()) {
                requiereForzar = true;
            }
        }
        return new ReconstruccionPlan(proveedorMovimientoId, ordenPago.getPrefijo(),
                ordenPago.getNumeroComprobante(), asientos, crear, actualizar, sinCambios,
                requiereForzar, List.of());
    }

    /**
     * Una OP directa no tiene proveedor ni facturas: el legacy la reconstruye con
     * {@code makeAsientosDirecta}, tomando como gastos las líneas al debe de su propio asiento.
     */
    private List<AsientoPropuesto> propuestasDe(ProveedorMovimiento ordenPago) {
        if (ordenPago.getProveedorId() != null) {
            return AsientoPropuestoBuilder.buildOrdenPago(ordenPagoPreparador.contextoDe(ordenPago), false);
        }
        return AsientoPropuestoBuilder.buildDirecta(
                ordenPagoPreparador.contextoDirectaDe(ordenPago, gastosDe(ordenPago)), false);
    }

    private List<ContextoGasto> gastosDe(ProveedorMovimiento ordenPago) {
        if (ordenPago.getFechaContable() == null || ordenPago.getOrdenContable() == null
                || ordenPago.getOrdenContable() == 0) {
            return List.of();
        }
        return cuentaMovimientoService.findAllByAsiento(ordenPago.getFechaContable(), ordenPago.getOrdenContable(), 0, 2)
                .stream()
                .filter(linea -> COMPROBANTE_COSTOS.equals(linea.getComprobanteId()))
                .filter(linea -> Byte.valueOf((byte) 1).equals(linea.getDebita()))
                .map(linea -> new ContextoGasto(linea.getNumeroCuenta(), linea.getImporte()))
                .toList();
    }

    private ReconstruccionAsiento comparar(AsientoPropuesto propuesto, ProveedorMovimiento ordenPago,
                                          Set<Long> facturasPago) {
        if (propuesto.ordenContable() == null) {
            return new ReconstruccionAsiento(propuesto.fechaContable(), null, propuesto.origenes(),
                    ReconstruccionAccion.CREAR, propuesto.lineas(), List.of(),
                    propuesto.lineas().size(), 0, false);
        }
        List<CuentaMovimiento> existentes = cuentaMovimientoService
                .findAllByAsiento(propuesto.fechaContable(), propuesto.ordenContable(), 0, 2);
        List<CuentaMovimiento> propias = existentes.stream()
                .filter(linea -> esLineaPropia(linea, propuesto.origenes(), ordenPago, facturasPago))
                .toList();
        boolean compartido = propias.size() < existentes.size();
        List<CuentaMovimiento> pendientes = new ArrayList<>(propias);
        List<LineaPropuesta> aAgregar = new ArrayList<>();
        for (LineaPropuesta linea : propuesto.lineas()) {
            CuentaMovimiento encontrada = pendientes.stream()
                    .filter(actual -> coincide(actual, linea))
                    .findFirst()
                    .orElse(null);
            if (encontrada == null) {
                aAgregar.add(linea);
            } else {
                pendientes.remove(encontrada);
            }
        }
        List<Long> idsEliminar = pendientes.stream()
                .map(CuentaMovimiento::getCuentaMovimientoId)
                .toList();
        ReconstruccionAccion accion = aAgregar.isEmpty() && idsEliminar.isEmpty()
                ? ReconstruccionAccion.SIN_CAMBIOS
                : ReconstruccionAccion.ACTUALIZAR;
        return new ReconstruccionAsiento(propuesto.fechaContable(), propuesto.ordenContable(),
                propuesto.origenes(), accion, aAgregar, idsEliminar,
                propuesto.lineas().size(), propias.size(), compartido);
    }

    private Set<Long> facturasDePago(Long proveedorMovimientoId) {
        if (proveedorMovimientoId == null) {
            return Set.of();
        }
        return proveedorPagoService.findAllByProveedorMovimientoIdPago(proveedorMovimientoId).stream()
                .map(um.tesoreria.core.hexagonal.pagos.proveedorPago.domain.model.ProveedorPago::proveedorMovimientoIdFactura)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * Una línea es propia de este asiento sólo si su documento coincide con alguno de los orígenes
     * propuestos. En particular, una asignación de costos de OTRA factura no se considera propia
     * aunque comparta el tipo de comprobante (4/5), y una factura no se apropia de líneas de
     * asignación. Así la reconstrucción nunca borra líneas ajenas de un asiento compartido.
     */
    private boolean esLineaPropia(CuentaMovimiento linea, List<OrigenAsiento> origenes,
                                  ProveedorMovimiento ordenPago, Set<Long> facturasPago) {
        Set<Long> facturasOrigen = new HashSet<>();
        for (OrigenAsiento origen : origenes) {
            if (origen.tipo() == OrigenAsiento.Tipo.FACTURA) {
                facturasOrigen.add(origen.referenciaId());
            }
        }
        boolean hayFactura = !facturasOrigen.isEmpty();
        boolean hayEntrega = origenes.stream().anyMatch(o -> o.tipo() == OrigenAsiento.Tipo.ENTREGA);
        boolean hayValor = origenes.stream().anyMatch(o -> o.tipo() == OrigenAsiento.Tipo.VALOR
                || o.tipo() == OrigenAsiento.Tipo.ENCABEZADO);
        boolean asignacion = esAsignacion(linea);

        if (hayFactura && !hayEntrega) {
            if (asignacion) {
                return false;
            }
            Long pm = linea.getProveedorMovimientoId();
            if (pm != null && pm != 0L) {
                return facturasOrigen.contains(pm);
            }
            // Líneas nuevas de FacturaCompraService que históricamente quedaron con pm nulo:
            // se aceptan sólo si el comprobante coincide con el de la factura origen.
            for (Long facturaId : facturasOrigen) {
                ProveedorMovimiento factura = proveedorMovimientoService
                        .findByProveedorMovimientoId(facturaId);
                if (factura != null && Objects.equals(factura.getComprobanteId(), linea.getComprobanteId())) {
                    return true;
                }
            }
            return false;
        }
        if (hayEntrega) {
            // Las líneas de una asignación pertenecen a la factura de la entrega (pm = facturaId)
            // o, si las creó la reconstrucción, quedan sin pm. Un asiento manual (pm = 0) o de
            // otra factura no es propio.
            Long pm = linea.getProveedorMovimientoId();
            return pm == null || facturasPago.contains(pm);
        }
        if (hayValor) {
            if (asignacion) {
                return false;
            }
            Long pm = linea.getProveedorMovimientoId();
            if (pm != null && pm != 0L) {
                return pm.equals(ordenPago.getProveedorMovimientoId());
            }
            return Objects.equals(linea.getComprobanteId(), ordenPago.getComprobanteId());
        }
        return false;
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

    private boolean coincide(CuentaMovimiento actual, LineaPropuesta propuesta) {
        return igual(actual.getNumeroCuenta(), propuesta.numeroCuenta())
                && Objects.equals(actual.getDebita(), propuesta.debita())
                && igual(actual.getImporte(), propuesta.importe())
                && Objects.equals(actual.getComprobanteId(), propuesta.comprobanteId());
    }

    private boolean igual(BigDecimal uno, BigDecimal otro) {
        if (uno == null || otro == null) {
            return uno == null && otro == null;
        }
        return uno.compareTo(otro) == 0;
    }
}
