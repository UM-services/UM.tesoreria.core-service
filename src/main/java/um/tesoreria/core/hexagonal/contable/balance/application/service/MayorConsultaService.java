package um.tesoreria.core.hexagonal.contable.balance.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException.Codigo;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ComprobanteReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.CuentaReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorConsultaRequest;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorConsultaResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorCuentaResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorMovimientoResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MayorSaldoInicialResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.MovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.ProveedorMovimientoReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.ports.out.ContabilidadReportesGateway;
import um.tesoreria.core.hexagonal.contable.balance.domain.service.BalanceFechas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MayorConsultaService {

    private static final Byte SIN_APERTURA = (byte) 0;
    private static final Byte CON_APERTURA = (byte) 1;

    private final ContabilidadReportesGateway gateway;

    public MayorConsultaResponse consultar(MayorConsultaRequest request) {
        if (request == null || request.desde() == null || request.hasta() == null) {
            throw new MayorConsultaException(Codigo.FECHAS_REQUERIDAS, "Desde y hasta son obligatorios");
        }
        OffsetDateTime desde = request.desde();
        OffsetDateTime hasta = request.hasta();
        if (desde.isAfter(hasta)) {
            throw new MayorConsultaException(Codigo.DESDE_POSTERIOR, "La fecha desde no puede ser posterior a hasta");
        }
        List<EjercicioReporte> ejercicios = ejerciciosDelRango(desde, hasta);
        List<CuentaReporte> cuentas = resolverCuentas(request);
        Map<Integer, ComprobanteReporte> comprobantes = gateway.findAllComprobantes().stream()
                .collect(Collectors.toMap(ComprobanteReporte::comprobanteId, Function.identity(),
                        (actual, repetido) -> actual));

        List<MayorCuentaResponse> bloques = new ArrayList<>();
        for (CuentaReporte cuenta : cuentas) {
            bloques.add(armarCuenta(cuenta, desde, hasta, ejercicios, comprobantes));
        }
        return new MayorConsultaResponse(desde, hasta, bloques);
    }

    private List<EjercicioReporte> ejerciciosDelRango(OffsetDateTime desde, OffsetDateTime hasta) {
        List<EjercicioReporte> todos = gateway.findAllEjercicios().stream()
                .filter(e -> e.getFechaInicio() != null && e.getFechaFinal() != null)
                .sorted(Comparator.comparing(EjercicioReporte::getFechaInicio))
                .toList();
        EjercicioReporte actual = todos.stream()
                .filter(e -> contiene(e, desde))
                .findFirst()
                .orElseThrow(() -> new MayorConsultaException(Codigo.FUERA_DE_EJERCICIO,
                        "La fecha desde no pertenece a ningún ejercicio"));
        List<EjercicioReporte> rango = new ArrayList<>();
        rango.add(actual);
        while (hasta.isAfter(BalanceFechas.aInicioDeDia(actual.getFechaFinal()))) {
            LocalDate esperado = actual.getFechaFinal().plusDays(1);
            EjercicioReporte siguiente = todos.stream()
                    .filter(e -> e.getFechaInicio().equals(esperado))
                    .findFirst()
                    .orElse(null);
            if (siguiente == null) {
                boolean hayPosteriores = todos.stream().anyMatch(e -> e.getFechaInicio().isAfter(esperado));
                throw hayPosteriores
                        ? new MayorConsultaException(Codigo.EJERCICIOS_NO_CONSECUTIVOS,
                        "Los ejercicios del rango no son consecutivos: falta uno desde el " + esperado)
                        : new MayorConsultaException(Codigo.FUERA_DE_EJERCICIO,
                        "La fecha hasta no pertenece a ningún ejercicio");
            }
            rango.add(siguiente);
            actual = siguiente;
        }
        return rango;
    }

    private List<CuentaReporte> resolverCuentas(MayorConsultaRequest request) {
        boolean porLista = request.cuentas() != null && !request.cuentas().isEmpty();
        boolean porRango = informada(request.cuentaDesde()) || informada(request.cuentaHasta());
        if (porLista == porRango) {
            throw new MayorConsultaException(Codigo.SELECCION_INVALIDA,
                    "Indicar las cuentas por lista o por rango (desde y hasta), pero no ambas ni ninguna");
        }
        if (porLista) {
            TreeSet<BigDecimal> numeros = request.cuentas().stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(TreeSet::new));
            if (numeros.isEmpty()) {
                throw new MayorConsultaException(Codigo.SELECCION_INVALIDA, "La lista de cuentas está vacía");
            }
            List<CuentaReporte> cuentas = new ArrayList<>();
            for (BigDecimal numero : numeros) {
                cuentas.add(gateway.findCuentaByNumero(numero)
                        .orElseThrow(() -> new MayorConsultaException(Codigo.CUENTA_INEXISTENTE,
                                "No existe la cuenta " + numero.toPlainString())));
            }
            return cuentas;
        }
        BigDecimal cuentaDesde = request.cuentaDesde();
        BigDecimal cuentaHasta = request.cuentaHasta();
        if (!informada(cuentaDesde) || !informada(cuentaHasta) || cuentaDesde.compareTo(cuentaHasta) > 0) {
            throw new MayorConsultaException(Codigo.SELECCION_INVALIDA,
                    "El rango de cuentas requiere desde y hasta, con desde menor o igual a hasta");
        }
        List<CuentaReporte> cuentas = gateway.findAllCuentas().stream()
                .filter(c -> c.numeroCuenta() != null
                        && c.numeroCuenta().compareTo(cuentaDesde) >= 0
                        && c.numeroCuenta().compareTo(cuentaHasta) <= 0)
                .filter(c -> c.integradora() == null || c.integradora() == 0)
                .sorted(Comparator.comparing(CuentaReporte::numeroCuenta))
                .toList();
        if (cuentas.isEmpty()) {
            throw new MayorConsultaException(Codigo.RANGO_SIN_CUENTAS,
                    "No hay cuentas imputables entre " + cuentaDesde.toPlainString() + " y " + cuentaHasta.toPlainString());
        }
        return cuentas;
    }

    private MayorCuentaResponse armarCuenta(CuentaReporte cuenta, OffsetDateTime desde, OffsetDateTime hasta,
                                            List<EjercicioReporte> ejercicios, Map<Integer, ComprobanteReporte> comprobantes) {
        BigDecimal numeroCuenta = cuenta.numeroCuenta();
        OffsetDateTime inicioEjercicio = BalanceFechas.aInicioDeDia(
                Objects.requireNonNull(ejercicios.getFirst().getFechaInicio()));
        boolean arrancaConLaApertura = desde.withOffsetSameInstant(ZoneOffset.UTC).isEqual(inicioEjercicio);

        BigDecimal inicialDebe = BigDecimal.ZERO;
        BigDecimal inicialHaber = BigDecimal.ZERO;
        List<MovimientoReporte> lineas = new ArrayList<>();
        if (arrancaConLaApertura) {
            lineas.addAll(gateway.findMovimientosCuenta(numeroCuenta, desde, desde, CON_APERTURA));
        } else {
            List<BigDecimal> iniciales = gateway.saldoInicial(numeroCuenta, ejercicios.getFirst(), desde);
            inicialDebe = iniciales.get(0);
            inicialHaber = iniciales.get(1);
        }
        BigDecimal saldo = BigDecimal.ZERO.add(inicialDebe).setScale(2, RoundingMode.HALF_UP);
        saldo = saldo.subtract(inicialHaber).setScale(2, RoundingMode.HALF_UP);
        MayorSaldoInicialResponse saldoInicial = new MayorSaldoInicialResponse(inicialDebe, inicialHaber, saldo);

        lineas.addAll(gateway.findMovimientosCuenta(numeroCuenta, desde, hasta, SIN_APERTURA));

        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        List<MayorMovimientoResponse> movimientos = new ArrayList<>();
        for (MovimientoReporte movimiento : lineas) {
            BigDecimal debe = null;
            BigDecimal haber = null;
            if (movimiento.getDebita() == 1) {
                debe = movimiento.getImporte();
                totalDebe = totalDebe.add(debe);
                saldo = saldo.add(debe).setScale(2, RoundingMode.HALF_UP);
            } else {
                haber = movimiento.getImporte();
                totalHaber = totalHaber.add(haber);
                saldo = saldo.subtract(haber).setScale(2, RoundingMode.HALF_UP);
            }
            movimientos.add(armarMovimiento(movimiento, debe, haber, saldo, ejercicios, comprobantes));
        }
        return new MayorCuentaResponse(numeroCuenta, cuenta.nombre(), saldoInicial, movimientos,
                totalDebe.setScale(2, RoundingMode.HALF_UP), totalHaber.setScale(2, RoundingMode.HALF_UP), saldo);
    }

    private MayorMovimientoResponse armarMovimiento(MovimientoReporte movimiento, BigDecimal debe, BigDecimal haber,
                                                    BigDecimal saldo, List<EjercicioReporte> ejercicios,
                                                    Map<Integer, ComprobanteReporte> comprobantes) {
        EjercicioReporte ejercicio = ejercicios.stream()
                .filter(e -> movimiento.getFechaContable() != null && contiene(e, movimiento.getFechaContable()))
                .findFirst()
                .orElse(null);
        ComprobanteReporte comprobante = comprobantes.get(movimiento.getComprobanteId());
        String proveedor = movimiento.getProveedorId() != null && movimiento.getProveedorId() != 0
                ? movimiento.getProveedorRazonSocial() : null;

        String ordenPago = null;
        String beneficiario = null;
        if (movimiento.getProveedorMovimientoId() != null) {
            var proveedorPago = gateway.findProveedorPagoByFactura(movimiento.getProveedorMovimientoId());
            if (proveedorPago.isPresent() && proveedorPago.get().proveedorMovimientoIdPago() != null) {
                var ordenDePago = gateway.findProveedorMovimiento(proveedorPago.get().proveedorMovimientoIdPago());
                if (ordenDePago.isPresent()) {
                    var pm = ordenDePago.get();
                    String descripcion = pm.comprobanteDescripcion() == null ? "" : pm.comprobanteDescripcion();
                    ordenPago = descripcion + " / " + pm.prefijo() + " / " + pm.numeroComprobante();
                    beneficiario = pm.nombreBeneficiario();
                } else {
                    log.debug("Sin Orden Pago");
                }
            }
        }

        String ordenPagoValor = null;
        String valorConcepto = null;
        Long numeroValor = null;
        BigDecimal importeValor = null;
        var valorMovimiento = gateway.findValorMovimientoByContable(movimiento.getFechaContable(),
                movimiento.getOrdenContable());
        if (valorMovimiento.isPresent()) {
            var vm = valorMovimiento.get();
            var proveedorValor = gateway.findProveedorValorByValorMovimientoId(vm.valorMovimientoId());
            if (proveedorValor.isPresent()) {
                var pv = proveedorValor.get();
                var proveedorMovimiento = gateway.findProveedorMovimiento(pv.proveedorMovimientoId());
                if (proveedorMovimiento.isPresent()) {
                    var pm = proveedorMovimiento.get();
                    var valor = gateway.findValorById(vm.valorId());
                    if (valor.isPresent()) {
                        ordenPagoValor = pm.prefijo() + "/" + pm.numeroComprobante();
                        valorConcepto = valor.get().concepto();
                        numeroValor = vm.numero();
                        importeValor = vm.importe();
                    } else {
                        log.debug("Sin Tipo");
                    }
                } else {
                    log.debug("Sin Orden Pago");
                }
            } else {
                log.debug("Sin Pago");
            }
        } else {
            log.debug("Sin Valor");
        }

        return new MayorMovimientoResponse(
                movimiento.getFechaContable(),
                movimiento.getOrdenContable(),
                ejercicio == null ? null : ejercicio.getEjercicioId(),
                ejercicio == null ? null : ejercicio.getNombre(),
                comprobante == null ? null : comprobante.descripcion(),
                proveedor,
                movimiento.getConcepto(),
                ordenPago,
                beneficiario,
                debe,
                haber,
                saldo,
                ordenPagoValor,
                valorConcepto,
                numeroValor,
                importeValor);
    }

    private static boolean informada(BigDecimal cuenta) {
        return cuenta != null && cuenta.signum() != 0;
    }

    private static boolean contiene(EjercicioReporte ejercicio, OffsetDateTime fecha) {
        return !fecha.isBefore(BalanceFechas.aInicioDeDia(ejercicio.getFechaInicio()))
                && !fecha.isAfter(BalanceFechas.aInicioDeDia(ejercicio.getFechaFinal()));
    }
}
