package um.tesoreria.core.service.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.configuration.security.SedeAccessValidator;
import um.tesoreria.core.exception.BancoMovimientoException;
import um.tesoreria.core.exception.EjercicioException;
import um.tesoreria.core.exception.OrdenPagoNoEliminableException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ProveedorMovimientoException;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.kotlin.model.BancoMovimiento;
import um.tesoreria.core.kotlin.model.Ejercicio;
import um.tesoreria.core.kotlin.model.ProveedorPago;
import um.tesoreria.core.kotlin.model.ProveedorValor;
import um.tesoreria.core.kotlin.model.ValorMovimiento;
import um.tesoreria.core.service.BancoMovimientoService;
import um.tesoreria.core.service.EjercicioService;
import um.tesoreria.core.service.EntregaDetalleService;
import um.tesoreria.core.service.ProveedorPagoService;
import um.tesoreria.core.service.ProveedorValorService;
import um.tesoreria.core.service.ValorMovimientoService;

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
 * facturas ({@link OrdenPagoBloqueo}); las guardas se evalúan recién después, con datos estables.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class OrdenPagoEliminacionService {

    static final Integer COMPROBANTE_ORDEN_PAGO = 6;
    public static final String MOTIVO_ANULADA = "ANULADA";
    static final String ESTADO_ANULADO = "Anulado";

    private final ProveedorMovimientoService proveedorMovimientoService;
    private final CompraService compraService;
    private final EjercicioService ejercicioService;
    private final ProveedorValorService proveedorValorService;
    private final ValorMovimientoService valorMovimientoService;
    private final ProveedorPagoService proveedorPagoService;
    private final BancoMovimientoService bancoMovimientoService;
    private final EntregaDetalleService entregaDetalleService;
    private final SedeAccessValidator sedeAccessValidator;
    private final OrdenPagoBloqueo bloqueo;
    private final OrdenPagoAsientos asientos;

    public record Candidata(Long proveedorMovimientoId, Integer prefijo, Long numeroComprobante,
                            OffsetDateTime fechaComprobante, String nombreBeneficiario, String concepto,
                            BigDecimal importe, OffsetDateTime fechaAnulacion, String motivo,
                            Integer geograficaId, boolean ejercicioBloqueado) {
    }

    @Transactional(readOnly = true)
    public List<Candidata> candidatas(Integer ejercicioId, Long userId) {
        Integer geografica = sedeAccessValidator.resolverGeografica(userId, null);
        boolean bloqueado = ejercicioBloqueado(ejercicioId);
        Map<Long, ProveedorMovimiento> anuladas = new LinkedHashMap<>();
        proveedorMovimientoService.findAllEliminables(ejercicioId).stream()
                .filter(pm -> pm.getFechaAnulacion() != null)
                .forEach(pm -> anuladas.putIfAbsent(pm.getProveedorMovimientoId(), pm));
        return anuladas.values().stream()
                .filter(pm -> geografica == null || Objects.equals(geografica, pm.getGeograficaId()))
                .map(pm -> candidata(pm, bloqueado))
                .sorted(Comparator.comparing(Candidata::numeroComprobante,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .toList();
    }

    @Transactional
    public Candidata eliminar(Long proveedorMovimientoId, Long userId) {
        return eliminar(proveedorMovimientoId, userId, null);
    }

    /** Con {@code ejercicioId} la orden debe pertenecer a ese ejercicio (el del borrado masivo). */
    @Transactional
    public Candidata eliminar(Long proveedorMovimientoId, Long userId, Integer ejercicioId) {
        bloqueo.bloquear(proveedorMovimientoId);
        ProveedorMovimiento pm = proveedorMovimientoService.findByProveedorMovimientoId(proveedorMovimientoId);
        if (ejercicioId != null && !Objects.equals(ejercicioId, pm.getPrefijo())) {
            throw noEliminable("La orden de pago no pertenece al ejercicio " + ejercicioId);
        }
        sedeAccessValidator.validarGeografica(userId, pm.getGeograficaId());
        validarAnulada(pm);
        List<ProveedorPago> aplicaciones = proveedorPagoService.findAllByPago(proveedorMovimientoId);
        List<ValorMovimiento> valores = valoresDe(proveedorMovimientoId);
        validarSinCostos(proveedorMovimientoId);
        validarSinAsientos(pm, valores);
        validarValoresAnulados(valores);
        validarValoresPropios(proveedorMovimientoId, valores);
        List<BancoMovimiento> bancos = bancosDe(valores);
        validarBancos(bancos);
        List<ProveedorMovimiento> facturas = facturasDe(aplicaciones);
        validarFacturas(proveedorMovimientoId, aplicaciones, facturas);
        validarEjercicios(pm, facturas, valores, bancos);

        Candidata eliminada = candidata(pm, false);
        compraService.deleteComprobante(proveedorMovimientoId);
        log.info("Orden de pago eliminada -> {} (aplicaciones={}, valores={}, bancos={})",
                proveedorMovimientoId, aplicaciones.size(), valores.size(), bancos.size());
        return eliminada;
    }

    private static Candidata candidata(ProveedorMovimiento pm, boolean bloqueado) {
        return new Candidata(pm.getProveedorMovimientoId(), pm.getPrefijo(), pm.getNumeroComprobante(),
                pm.getFechaComprobante(), pm.getNombreBeneficiario(), pm.getConcepto(), pm.getImporte(),
                pm.getFechaAnulacion(), MOTIVO_ANULADA, pm.getGeograficaId(), bloqueado);
    }

    private static OrdenPagoNoEliminableException noEliminable(String mensaje) {
        return new OrdenPagoNoEliminableException(OrdenPagoNoEliminableException.NO_ELIMINABLE, mensaje);
    }

    private static OrdenPagoNoEliminableException rechazo(String codigo, String mensaje) {
        return new OrdenPagoNoEliminableException(codigo, mensaje);
    }

    private void validarAnulada(ProveedorMovimiento pm) {
        if (!COMPROBANTE_ORDEN_PAGO.equals(pm.getComprobanteId())) {
            throw noEliminable("El comprobante no es una orden de pago");
        }
        if (pm.getFechaAnulacion() == null) {
            throw noEliminable("La orden de pago no está anulada");
        }
        if (pm.getPrefijo() == null || pm.getPrefijo() <= 0) {
            throw noEliminable("La orden de pago no tiene un ejercicio válido");
        }
        if (pm.getFechaComprobante() == null) {
            throw noEliminable("La orden de pago no tiene fecha de comprobante");
        }
    }

    private List<ValorMovimiento> valoresDe(Long proveedorMovimientoId) {
        return proveedorValorService.findAllByProveedorMovimientoId(proveedorMovimientoId).stream()
                .map(pv -> valorMovimientoService.findByValorMovimientoId(pv.getValorMovimientoId()))
                .toList();
    }

    private void validarSinCostos(Long proveedorMovimientoId) {
        if (!entregaDetalleService.findAllByProveedorMovimientoId(proveedorMovimientoId).isEmpty()) {
            throw rechazo(OrdenPagoNoEliminableException.COSTOS_ASIGNADOS,
                    "La orden de pago tiene costos asignados");
        }
    }

    private void validarSinAsientos(ProveedorMovimiento pm, List<ValorMovimiento> valores) {
        if (pm.getFechaContable() != null) {
            throw rechazo(OrdenPagoNoEliminableException.ASIENTO_PROPIO,
                    "La orden de pago tiene un asiento contable propio; Contabilidad debe revisarlo");
        }
        if (asientos.referenciadaPorAsientos(pm.getProveedorMovimientoId())) {
            throw rechazo(OrdenPagoNoEliminableException.ASIENTO_PROPIO,
                    "Hay asientos contables que referencian a la orden de pago; Contabilidad debe revisarlos");
        }
        for (ValorMovimiento valor : valores) {
            if (valor.getFechaContable() != null || valor.getFechaContableAnulacion() != null) {
                throw rechazo(OrdenPagoNoEliminableException.ASIENTO_VALOR,
                        "Un valor de la orden tiene asiento o contraasiento contable; Contabilidad debe revisarlo");
            }
        }
    }

    private void validarValoresAnulados(List<ValorMovimiento> valores) {
        for (ValorMovimiento valor : valores) {
            if (!ESTADO_ANULADO.equalsIgnoreCase(valor.getEstado())) {
                throw rechazo(OrdenPagoNoEliminableException.VALOR_NO_ANULADO,
                        "Un valor de la orden no figura como anulado");
            }
        }
    }

    private void validarValoresPropios(Long proveedorMovimientoId, List<ValorMovimiento> valores) {
        for (ValorMovimiento valor : valores) {
            boolean compartido = proveedorValorService.findAllByValorMovimientoId(valor.getValorMovimientoId())
                    .stream()
                    .map(ProveedorValor::getProveedorMovimientoId)
                    .anyMatch(id -> !Objects.equals(id, proveedorMovimientoId));
            if (compartido) {
                throw rechazo(OrdenPagoNoEliminableException.VALOR_COMPARTIDO,
                        "Un valor de la orden también pertenece a otra orden de pago");
            }
        }
    }

    private List<BancoMovimiento> bancosDe(List<ValorMovimiento> valores) {
        List<BancoMovimiento> bancos = new ArrayList<>();
        for (ValorMovimiento valor : valores) {
            try {
                bancos.add(bancoMovimientoService.findByValorMovimientoId(valor.getValorMovimientoId()));
            } catch (BancoMovimientoException e) {
                log.debug("Sin BancoMovimiento -> {}", e.getMessage());
            }
        }
        return bancos;
    }

    private void validarBancos(List<BancoMovimiento> bancos) {
        for (BancoMovimiento banco : bancos) {
            if (banco.getFechaConciliacion() != null) {
                throw rechazo(OrdenPagoNoEliminableException.BANCO_CONCILIADO,
                        "El libro banco de un valor de la orden está conciliado");
            }
            if (banco.getFechaContable() != null) {
                throw rechazo(OrdenPagoNoEliminableException.ASIENTO_VALOR,
                        "El libro banco de un valor de la orden tiene asiento contable; Contabilidad debe revisarlo");
            }
        }
    }

    private List<ProveedorMovimiento> facturasDe(List<ProveedorPago> aplicaciones) {
        return aplicaciones.stream()
                .map(ProveedorPago::getProveedorMovimientoIdFactura)
                .distinct()
                .sorted()
                .map(this::factura)
                .toList();
    }

    private ProveedorMovimiento factura(Long facturaId) {
        try {
            return proveedorMovimientoService.findByProveedorMovimientoId(facturaId);
        } catch (ProveedorMovimientoException e) {
            throw rechazo(OrdenPagoNoEliminableException.FACTURA_INCONSISTENTE,
                    "Una aplicación de la orden apunta a una factura que no existe (" + facturaId + ")");
        }
    }

    /**
     * Cada factura debe poder restituir lo aplicado por esta orden sin quedar por debajo de lo que
     * le aplican las demás órdenes (ni en negativo): si no, el saldo ya era incoherente.
     */
    private void validarFacturas(Long ordenId, List<ProveedorPago> aplicaciones,
                                 List<ProveedorMovimiento> facturas) {
        for (ProveedorMovimiento factura : facturas) {
            BigDecimal propias = aplicaciones.stream()
                    .filter(a -> Objects.equals(a.getProveedorMovimientoIdFactura(), factura.getProveedorMovimientoId()))
                    .map(ProveedorPago::getImporteAplicado)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal ajenas = proveedorPagoService.findAllByFactura(factura.getProveedorMovimientoId()).stream()
                    .filter(a -> !Objects.equals(a.getProveedorMovimientoIdPago(), ordenId))
                    .map(ProveedorPago::getImporteAplicado)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal cancelado = factura.getCancelado() == null ? BigDecimal.ZERO : factura.getCancelado();
            BigDecimal resultante = cancelado.subtract(propias);
            if (cancelado.signum() < 0 || resultante.signum() < 0 || resultante.compareTo(ajenas) < 0) {
                throw rechazo(OrdenPagoNoEliminableException.FACTURA_INCONSISTENTE,
                        "La factura " + factura.getProveedorMovimientoId()
                                + " tiene un saldo cancelado incoherente con sus pagos; no se libera");
            }
        }
    }

    private void validarEjercicios(ProveedorMovimiento pm, List<ProveedorMovimiento> facturas,
                                   List<ValorMovimiento> valores, List<BancoMovimiento> bancos) {
        Set<OffsetDateTime> fechas = new LinkedHashSet<>();
        fechas.add(pm.getFechaComprobante());
        fechas.add(pm.getFechaAnulacion());
        facturas.forEach(f -> {
            fechas.add(f.getFechaComprobante());
            fechas.add(f.getFechaContable());
        });
        valores.forEach(v -> {
            fechas.add(v.getFechaEmision());
            fechas.add(v.getFechaEfectivizacion());
        });
        bancos.forEach(b -> fechas.add(b.getFecha()));
        List<String> bloqueados = new ArrayList<>();
        Ejercicio delPrefijo = ejercicioPorId(pm.getPrefijo());
        if (delPrefijo.getBloqueado() == 1) {
            bloqueados.add(String.valueOf(pm.getPrefijo()));
        }
        for (OffsetDateTime fecha : fechas) {
            if (fecha == null) {
                continue;
            }
            Ejercicio ejercicio = ejercicioPorFecha(fecha);
            String id = String.valueOf(ejercicio.getEjercicioId());
            if (ejercicio.getBloqueado() == 1 && !bloqueados.contains(id)) {
                bloqueados.add(id);
            }
        }
        if (!bloqueados.isEmpty()) {
            throw new OrdenPagoNoEliminableException(OrdenPagoNoEliminableException.EJERCICIO_BLOQUEADO,
                    "El ejercicio " + String.join(", ", bloqueados)
                            + " está bloqueado: la orden, una factura o un valor pertenecen a un ejercicio cerrado");
        }
    }

    private Ejercicio ejercicioPorId(Integer ejercicioId) {
        try {
            return ejercicioService.findByEjercicioId(ejercicioId);
        } catch (EjercicioException e) {
            throw noEliminable("No existe el ejercicio " + ejercicioId);
        }
    }

    private Ejercicio ejercicioPorFecha(OffsetDateTime fecha) {
        try {
            return ejercicioService.findByFecha(fecha);
        } catch (EjercicioException e) {
            throw noEliminable("No existe un ejercicio para la fecha " + fecha.toLocalDate());
        }
    }

    private boolean ejercicioBloqueado(Integer ejercicioId) {
        try {
            return ejercicioService.findByEjercicioId(ejercicioId).getBloqueado() == 1;
        } catch (EjercicioException e) {
            return false;
        }
    }
}
