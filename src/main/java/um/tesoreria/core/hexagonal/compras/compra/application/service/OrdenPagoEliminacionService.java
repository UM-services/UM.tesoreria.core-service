package um.tesoreria.core.hexagonal.compras.compra.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.OrdenPagoNoEncontradaException;
import um.tesoreria.core.hexagonal.compras.compra.domain.model.OrdenPagoEliminable;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.AplicacionData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.BancoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.EjercicioData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.MovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionGateway.ValorData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.OrdenPagoEliminacionSedePort;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Eliminación de órdenes de pago anuladas (`frmEliminarOrdenPago`).
 *
 * <p>Sólo se eliminan órdenes anuladas. Todo se valida antes de escribir y, si algo no cierra, la
 * orden se rechaza sin ningún efecto: ejercicio cerrado (de la orden, de sus facturas o de sus
 * valores), asiento propio, de un valor o del libro banco, contraasiento de anulación, valor
 * compartido con otra orden, libro banco conciliado, costos asignados o aplicaciones que
 * dejarían una factura con saldo incoherente. Superadas las guardas delega el borrado en
 * {@link CompraService#deleteComprobante}, sin modificarla: restituye a cada factura sólo el
 * importe aplicado por esta orden (los demás pagos quedan) y borra aplicaciones, valores y libro
 * banco. Los asientos nunca se borran desde acá.
 *
 * <p>Cada llamada es una transacción propia que empieza bloqueando la orden, sus aplicaciones y sus
 * facturas; las guardas se evalúan recién después, con datos estables.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrdenPagoEliminacionService {

    static final Integer COMPROBANTE_ORDEN_PAGO = 6;
    public static final String MOTIVO_ANULADA = "ANULADA";
    static final String ESTADO_ANULADO = "Anulado";

    private final OrdenPagoEliminacionGateway gateway;
    private final OrdenPagoEliminacionSedePort sedePort;
    private final CompraService compraService;

    @Transactional(readOnly = true)
    public List<OrdenPagoEliminable> candidatas(Integer ejercicioId, Long userId) {
        Integer geografica = sedePort.resolverGeografica(userId);
        boolean bloqueado = ejercicioBloqueado(ejercicioId);
        Map<Long, MovimientoData> anuladas = new LinkedHashMap<>();
        gateway.findEliminables(ejercicioId).stream()
                .filter(pm -> pm.fechaAnulacion() != null)
                .forEach(pm -> anuladas.putIfAbsent(pm.proveedorMovimientoId(), pm));
        return anuladas.values().stream()
                .filter(pm -> geografica == null || Objects.equals(geografica, pm.geograficaId()))
                .map(pm -> candidata(pm, bloqueado))
                .sorted(Comparator.comparing(OrdenPagoEliminable::numeroComprobante,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Transactional
    public OrdenPagoEliminable eliminar(Long proveedorMovimientoId, Long userId) {
        return eliminar(proveedorMovimientoId, userId, null);
    }

    /** Con {@code ejercicioId} la orden debe pertenecer a ese ejercicio (el del borrado masivo). */
    @Transactional
    public OrdenPagoEliminable eliminar(Long proveedorMovimientoId, Long userId, Integer ejercicioId) {
        gateway.bloquear(proveedorMovimientoId);
        MovimientoData pm = gateway.findMovimiento(proveedorMovimientoId)
                .orElseThrow(() -> new OrdenPagoNoEncontradaException(proveedorMovimientoId));
        if (ejercicioId != null && !Objects.equals(ejercicioId, pm.prefijo())) {
            throw noEliminable("La orden de pago no pertenece al ejercicio " + ejercicioId);
        }
        sedePort.validarGeografica(userId, pm.geograficaId());
        validarAnulada(pm);
        List<AplicacionData> aplicaciones = gateway.findAplicacionesByOrden(proveedorMovimientoId);
        List<ValorData> valores = valoresDe(proveedorMovimientoId);
        validarSinCostos(proveedorMovimientoId);
        validarSinAsientos(pm, valores);
        validarValoresAnulados(valores);
        validarValoresPropios(proveedorMovimientoId, valores);
        List<BancoData> bancos = bancosDe(valores);
        validarBancos(bancos);
        List<MovimientoData> facturas = facturasDe(aplicaciones);
        validarFacturas(proveedorMovimientoId, aplicaciones, facturas);
        validarEjercicios(pm, facturas, valores, bancos);

        OrdenPagoEliminable eliminada = candidata(pm, false);
        compraService.deleteComprobante(proveedorMovimientoId);
        log.info("Orden de pago eliminada -> {} (aplicaciones={}, valores={}, bancos={})",
                proveedorMovimientoId, aplicaciones.size(), valores.size(), bancos.size());
        return eliminada;
    }

    private static OrdenPagoEliminable candidata(MovimientoData pm, boolean bloqueado) {
        return new OrdenPagoEliminable(pm.proveedorMovimientoId(), pm.prefijo(), pm.numeroComprobante(),
                pm.fechaComprobante(), pm.nombreBeneficiario(), pm.concepto(), pm.importe(),
                pm.fechaAnulacion(), MOTIVO_ANULADA, pm.geograficaId(), bloqueado);
    }

    private static OrdenPagoNoEliminableException noEliminable(String mensaje) {
        return new OrdenPagoNoEliminableException(OrdenPagoNoEliminableException.NO_ELIMINABLE, mensaje);
    }

    private static OrdenPagoNoEliminableException rechazo(String codigo, String mensaje) {
        return new OrdenPagoNoEliminableException(codigo, mensaje);
    }

    private void validarAnulada(MovimientoData pm) {
        if (!COMPROBANTE_ORDEN_PAGO.equals(pm.comprobanteId())) {
            throw noEliminable("El comprobante no es una orden de pago");
        }
        if (pm.fechaAnulacion() == null) {
            throw noEliminable("La orden de pago no está anulada");
        }
        if (pm.prefijo() == null || pm.prefijo() <= 0) {
            throw noEliminable("La orden de pago no tiene un ejercicio válido");
        }
        if (pm.fechaComprobante() == null) {
            throw noEliminable("La orden de pago no tiene fecha de comprobante");
        }
    }

    private List<ValorData> valoresDe(Long proveedorMovimientoId) {
        return gateway.findValorMovimientoIdsByOrden(proveedorMovimientoId).stream()
                .map(id -> gateway.findValorMovimiento(id)
                        .orElseThrow(() -> noEliminable("Un valor de la orden no existe (" + id + ")")))
                .toList();
    }

    private void validarSinCostos(Long proveedorMovimientoId) {
        if (gateway.tieneCostosAsignados(proveedorMovimientoId)) {
            throw rechazo(OrdenPagoNoEliminableException.COSTOS_ASIGNADOS,
                    "La orden de pago tiene costos asignados");
        }
    }

    private void validarSinAsientos(MovimientoData pm, List<ValorData> valores) {
        if (pm.fechaContable() != null) {
            throw rechazo(OrdenPagoNoEliminableException.ASIENTO_PROPIO,
                    "La orden de pago tiene un asiento contable propio; Contabilidad debe revisarlo");
        }
        if (gateway.referenciadaPorAsientos(pm.proveedorMovimientoId())) {
            throw rechazo(OrdenPagoNoEliminableException.ASIENTO_PROPIO,
                    "Hay asientos contables que referencian a la orden de pago; Contabilidad debe revisarlos");
        }
        for (ValorData valor : valores) {
            if (valor.fechaContable() != null || valor.fechaContableAnulacion() != null) {
                throw rechazo(OrdenPagoNoEliminableException.ASIENTO_VALOR,
                        "Un valor de la orden tiene asiento o contraasiento contable; Contabilidad debe revisarlo");
            }
        }
    }

    private void validarValoresAnulados(List<ValorData> valores) {
        for (ValorData valor : valores) {
            if (!ESTADO_ANULADO.equalsIgnoreCase(valor.estado())) {
                throw rechazo(OrdenPagoNoEliminableException.VALOR_NO_ANULADO,
                        "Un valor de la orden no figura como anulado");
            }
        }
    }

    private void validarValoresPropios(Long proveedorMovimientoId, List<ValorData> valores) {
        for (ValorData valor : valores) {
            boolean compartido = gateway.findOrdenIdsByValorMovimiento(valor.valorMovimientoId()).stream()
                    .anyMatch(id -> !Objects.equals(id, proveedorMovimientoId));
            if (compartido) {
                throw rechazo(OrdenPagoNoEliminableException.VALOR_COMPARTIDO,
                        "Un valor de la orden también pertenece a otra orden de pago");
            }
        }
    }

    private List<BancoData> bancosDe(List<ValorData> valores) {
        List<BancoData> bancos = new ArrayList<>();
        for (ValorData valor : valores) {
            gateway.findBancoMovimientoByValorMovimiento(valor.valorMovimientoId()).ifPresent(bancos::add);
        }
        return bancos;
    }

    private void validarBancos(List<BancoData> bancos) {
        for (BancoData banco : bancos) {
            if (banco.fechaConciliacion() != null) {
                throw rechazo(OrdenPagoNoEliminableException.BANCO_CONCILIADO,
                        "El libro banco de un valor de la orden está conciliado");
            }
            if (banco.fechaContable() != null) {
                throw rechazo(OrdenPagoNoEliminableException.ASIENTO_VALOR,
                        "El libro banco de un valor de la orden tiene asiento contable; Contabilidad debe revisarlo");
            }
        }
    }

    private List<MovimientoData> facturasDe(List<AplicacionData> aplicaciones) {
        return aplicaciones.stream()
                .map(AplicacionData::facturaId)
                .distinct()
                .sorted()
                .map(this::factura)
                .toList();
    }

    private MovimientoData factura(Long facturaId) {
        return gateway.findMovimiento(facturaId).orElseThrow(() ->
                rechazo(OrdenPagoNoEliminableException.FACTURA_INCONSISTENTE,
                        "Una aplicación de la orden apunta a una factura que no existe (" + facturaId + ")"));
    }

    /**
     * Cada factura debe poder restituir lo aplicado por esta orden sin quedar por debajo de lo que
     * le aplican las demás órdenes (ni en negativo): si no, el saldo ya era incoherente.
     */
    private void validarFacturas(Long ordenId, List<AplicacionData> aplicaciones, List<MovimientoData> facturas) {
        for (MovimientoData factura : facturas) {
            BigDecimal propias = aplicaciones.stream()
                    .filter(a -> Objects.equals(a.facturaId(), factura.proveedorMovimientoId()))
                    .map(AplicacionData::importeAplicado)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal ajenas = gateway.findAplicacionesByFactura(factura.proveedorMovimientoId()).stream()
                    .filter(a -> !Objects.equals(a.ordenPagoId(), ordenId))
                    .map(AplicacionData::importeAplicado)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal cancelado = factura.cancelado() == null ? BigDecimal.ZERO : factura.cancelado();
            BigDecimal resultante = cancelado.subtract(propias);
            if (cancelado.signum() < 0 || resultante.signum() < 0 || resultante.compareTo(ajenas) < 0) {
                throw rechazo(OrdenPagoNoEliminableException.FACTURA_INCONSISTENTE,
                        "La factura " + factura.proveedorMovimientoId()
                                + " tiene un saldo cancelado incoherente con sus pagos; no se libera");
            }
        }
    }

    private void validarEjercicios(MovimientoData pm, List<MovimientoData> facturas,
                                   List<ValorData> valores, List<BancoData> bancos) {
        Set<OffsetDateTime> fechas = new LinkedHashSet<>();
        fechas.add(pm.fechaComprobante());
        fechas.add(pm.fechaAnulacion());
        facturas.forEach(f -> {
            fechas.add(f.fechaComprobante());
            fechas.add(f.fechaContable());
        });
        valores.forEach(v -> {
            fechas.add(v.fechaEmision());
            fechas.add(v.fechaEfectivizacion());
        });
        bancos.forEach(b -> fechas.add(b.fecha()));
        List<String> bloqueados = new ArrayList<>();
        EjercicioData delPrefijo = gateway.findEjercicio(pm.prefijo())
                .orElseThrow(() -> noEliminable("No existe el ejercicio " + pm.prefijo()));
        if (delPrefijo.bloqueado()) {
            bloqueados.add(String.valueOf(pm.prefijo()));
        }
        for (OffsetDateTime fecha : fechas) {
            if (fecha == null) {
                continue;
            }
            EjercicioData ejercicio = gateway.findEjercicioByFecha(fecha)
                    .orElseThrow(() -> noEliminable("No existe un ejercicio para la fecha " + fecha.toLocalDate()));
            String id = String.valueOf(ejercicio.ejercicioId());
            if (ejercicio.bloqueado() && !bloqueados.contains(id)) {
                bloqueados.add(id);
            }
        }
        if (!bloqueados.isEmpty()) {
            throw rechazo(OrdenPagoNoEliminableException.EJERCICIO_BLOQUEADO,
                    "El ejercicio " + String.join(", ", bloqueados)
                            + " está bloqueado: la orden, una factura o un valor pertenecen a un ejercicio cerrado");
        }
    }

    private boolean ejercicioBloqueado(Integer ejercicioId) {
        return gateway.findEjercicio(ejercicioId).map(EjercicioData::bloqueado).orElse(false);
    }
}
