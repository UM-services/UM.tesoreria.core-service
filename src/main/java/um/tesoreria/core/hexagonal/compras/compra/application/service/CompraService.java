package um.tesoreria.core.hexagonal.compras.compra.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.ComprobanteAnulacionException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.CompraNoEncontradoException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.ContableException;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.PermisoInsuficienteException;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.AsientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.BancoMovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ComprobanteData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.LineaAsiento;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.MovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ProveedorData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ProveedorValorData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ValorData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ValorMovimientoData;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@RequiredArgsConstructor
public class CompraService {

    /** Clave que habilita anular comprobantes que son orden de pago (flag legacy `habilitaOPeliminacion`). */
    public static final String PERMISO_ANULAR_ORDEN_PAGO = "pagos.comprobantes.anular_op";

    private final CompraGateway gateway;

    @Transactional
    public void anularComprobante(Long proveedorMovimientoId, Long userId) {
        MovimientoData movimiento = movimiento(proveedorMovimientoId);

        List<String> motivos = new ArrayList<>();
        if (movimiento.fechaAnulacion() != null) {
            motivos.add(ComprobanteAnulacionException.YA_ANULADA);
        }
        if (!gateway.findEntregaDetallesByMovimiento(proveedorMovimientoId).isEmpty()) {
            motivos.add(ComprobanteAnulacionException.COSTOS_ASIGNADOS);
        }
        if (!motivos.isEmpty()) {
            throw new ComprobanteAnulacionException(motivos);
        }

        ComprobanteData comprobante = movimiento.comprobante();
        boolean esOrdenPago = comprobante != null && comprobante.ordenPago() != null
                && comprobante.ordenPago() != 0;
        if (esOrdenPago && !gateway.hasPermission(userId, PERMISO_ANULAR_ORDEN_PAGO)) {
            throw new PermisoInsuficienteException(PERMISO_ANULAR_ORDEN_PAGO);
        }

        deleteComprobante(proveedorMovimientoId);
    }

    @Transactional
    public void deleteComprobante(Long proveedorMovimientoId) {
        List<CompraGateway.PagoData> pagos = gateway.findPagosByMovimientoPago(proveedorMovimientoId);
        List<Long> pagoIds = pagos.stream().map(CompraGateway.PagoData::proveedorPagoId).toList();

        for (CompraGateway.PagoData pago : pagos) {
            MovimientoData factura = movimiento(pago.proveedorMovimientoIdFactura());
            BigDecimal cancelado = factura.cancelado() == null
                    ? BigDecimal.ZERO
                    : factura.cancelado();
            BigDecimal nuevoCancelado = cancelado.subtract(pago.importeAplicado())
                    .setScale(2, RoundingMode.HALF_UP);
            gateway.updateMovimientoCancelado(factura.proveedorMovimientoId(), nuevoCancelado);
        }
        gateway.deletePagosByIds(pagoIds);

        List<ProveedorValorData> proveedorValores =
                gateway.findProveedorValoresByMovimiento(proveedorMovimientoId);
        List<ValorMovimientoData> valorMovimientos = proveedorValores.stream()
                .map(pv -> valorMovimiento(pv.valorMovimientoId()))
                .toList();

        for (ValorMovimientoData vm : valorMovimientos) {
            if (vm.fechaContable() != null) {
                if (!gateway.deleteAsiento(vm.fechaContable(), vm.ordenContable())) {
                    throw new ContableException(vm.fechaContable(), vm.ordenContable());
                }
            }
        }

        MovimientoData movimiento = movimiento(proveedorMovimientoId);
        if (movimiento.fechaContable() != null) {
            if (!gateway.deleteAsiento(movimiento.fechaContable(), movimiento.ordenContable())) {
                throw new ContableException(movimiento.fechaContable(), movimiento.ordenContable());
            }
        }

        List<Long> bancoMovimientoIds = new ArrayList<>();
        for (ValorMovimientoData vm : valorMovimientos) {
            gateway.findBancoMovimientoByValorMovimiento(vm.valorMovimientoId())
                    .ifPresent(bm -> bancoMovimientoIds.add(bm.bancoMovimientoId()));
        }
        List<Long> proveedorValorIds = proveedorValores.stream()
                .map(ProveedorValorData::proveedorValorId).toList();
        List<Long> valorMovimientoIds = valorMovimientos.stream()
                .map(ValorMovimientoData::valorMovimientoId).toList();

        gateway.deleteBancoMovimientosByIds(bancoMovimientoIds);
        gateway.deleteProveedorValoresByIds(proveedorValorIds);
        gateway.deleteValorMovimientosByIds(valorMovimientoIds);

        List<Long> proveedorArticuloIds = gateway.findProveedorArticulos(proveedorMovimientoId, false)
                .stream().map(CompraGateway.ProveedorArticuloData::proveedorArticuloId).toList();
        if (!proveedorArticuloIds.isEmpty()) {
            gateway.deleteProveedorArticuloTracksByIds(proveedorArticuloIds);
            gateway.flush();
            gateway.deleteProveedorArticulosByIds(proveedorArticuloIds);
            gateway.flush();
        }

        gateway.deleteMovimiento(proveedorMovimientoId);
    }

    @Transactional
    public void anulateValor(Long valorMovimientoId, OffsetDateTime fechaContableAnulacion) {
        ValorMovimientoData vm = valorMovimiento(valorMovimientoId);
        OffsetDateTime fechaContable = vm.fechaContable();
        Integer ordenContable = vm.ordenContable();
        int bloqueado = fechaContable == null ? 0 : gateway.ejercicioBloqueado(fechaContable);

        vm = conEstado(vm, "Anulado");

        if (bloqueado == 0) {
            vm = conContable(vm, null, null);
            gateway.updateValorMovimiento(vm.valorMovimientoId(), vm);
            if (fechaContable != null) {
                gateway.deleteAsiento(fechaContable, ordenContable);
            }
            gateway.findBancoMovimientoByValorMovimiento(vm.valorMovimientoId())
                    .ifPresent(bm -> gateway.updateBancoMovimiento(bm.bancoMovimientoId(),
                            conAnuladoSinContable(bm)));
        }

        if (bloqueado == 1) {
            AsientoData contra = gateway.contraAsiento(fechaContable, ordenContable, fechaContableAnulacion);
            vm = conAnulacionContable(vm, contra.fechaContable(), contra.ordenContable());
            gateway.updateValorMovimiento(vm.valorMovimientoId(), vm);
            gateway.findBancoMovimientoByValorMovimiento(vm.valorMovimientoId())
                    .ifPresent(bm -> gateway.updateBancoMovimiento(bm.bancoMovimientoId(), conAnulado(bm)));
        }
    }

    @Transactional
    public void deleteValor(Long valorMovimientoId) {
        ValorMovimientoData vm = valorMovimiento(valorMovimientoId);
        OffsetDateTime fechaContable = vm.fechaContable();
        Integer ordenContable = vm.ordenContable();

        for (ProveedorValorData pv : gateway.findProveedorValoresByValorMovimiento(valorMovimientoId)) {
            gateway.deleteProveedorValor(pv.proveedorValorId());
        }

        gateway.findBancoMovimientoByValorMovimiento(valorMovimientoId)
                .ifPresent(bm -> gateway.deleteBancoMovimiento(bm.bancoMovimientoId()));

        gateway.deleteValorMovimiento(valorMovimientoId);

        if (fechaContable != null) {
            gateway.deleteAsiento(fechaContable, ordenContable);
        }
    }

    @Transactional
    public void anulateOPago(Long proveedorMovimientoId) {
        movimiento(proveedorMovimientoId);
        OffsetDateTime hoy = hoyUtc();
        gateway.updateMovimientoFechaAnulacion(proveedorMovimientoId, hoy);
        for (ValorMovimientoData vm : gateway.findValorMovimientosByOrdenPago(proveedorMovimientoId)) {
            anulateValor(vm.valorMovimientoId(), hoy);
        }
    }

    @Transactional
    public void addValores(Long proveedorMovimientoId, List<ValorMovimientoData> valorMovimientos) {
        int orden = gateway.findLastProveedorValorByMovimiento(proveedorMovimientoId)
                .map(ProveedorValorData::orden).orElse(0);
        MovimientoData movimiento = movimiento(proveedorMovimientoId);
        ComprobanteData comprobante = movimiento.comprobante();
        ProveedorData proveedor = movimiento.proveedor();
        String datoProveedor = "";
        Integer proveedorId = null;
        if (proveedor != null) {
            datoProveedor = proveedor.razonSocial() + " (" + proveedor.cuit() + ")";
            proveedorId = proveedor.proveedorId();
        }
        String concepto = "Pago " + new DecimalFormat("0000").format(movimiento.prefijo()) + "-"
                + new DecimalFormat("00000000").format(movimiento.numeroComprobante()) + " - " + datoProveedor;

        for (ValorMovimientoData vm : valorMovimientos) {
            AsientoData asiento = gateway.nextAsiento(vm.fechaEmision());
            OffsetDateTime fechaContable = asiento.fechaContable();
            Integer ordenContable = asiento.ordenContable();
            BigDecimal numeroCuenta = proveedor != null && proveedor.numeroCuenta() != null
                    ? proveedor.numeroCuenta()
                    : new BigDecimal(20101090099L);

            byte debitaProveedor = comprobante != null && comprobante.debita() != null
                    && comprobante.debita() == 1 ? (byte) 1 : (byte) 0;
            List<LineaAsiento> lineas = new ArrayList<>();
            lineas.add(new LineaAsiento(numeroCuenta, debitaProveedor,
                    comprobante == null ? null : comprobante.comprobanteId(), concepto,
                    abs(vm.importe()), proveedorId, null, null));

            BigDecimal cuenta = null;
            if (vm.bancariaIdOrigen() != null) {
                cuenta = Objects.requireNonNull(gateway.findBancariaNumeroCuenta(vm.bancariaIdOrigen()),
                        "Cuenta contable bancaria requerida");
            }
            ValorData valor = findValor(vm.valorId());
            if (cuenta == null) {
                cuenta = valor.numeroCuenta();
            }
            lineas.add(new LineaAsiento(cuenta, (byte) (1 - debitaProveedor),
                    comprobante == null ? null : comprobante.comprobanteId(), concepto,
                    abs(vm.importe()), proveedorId, null, null));

            gateway.saveAsiento(fechaContable, ordenContable, proveedorMovimientoId, concepto, lineas);

            vm = conContable(vm, fechaContable, ordenContable);
            vm = gateway.createValorMovimiento(vm);

            gateway.createProveedorValor(proveedorMovimientoId, ++orden, vm.valorMovimientoId());

            if (vm.bancariaIdOrigen() != null) {
                BigDecimal numeroCuentaBanco = gateway.findBancariaNumeroCuenta(vm.bancariaIdOrigen());
                valor = findValor(vm.valorId());
                Long ordenLibro = gateway.nextBancoMovimientoOrden(vm.bancariaIdOrigen(), vm.fechaEmision());
                String tipo = valor.categoria();
                if ("Transferencia".equals(tipo)) {
                    tipo = "TransferenciaS";
                }
                gateway.createBancoMovimiento(new BancoMovimientoData(null,
                        vm.bancariaIdOrigen(), vm.fechaEmision(), ordenLibro, tipo,
                        String.valueOf(vm.numero()), concepto, vm.importe(), numeroCuentaBanco,
                        (byte) 0, null, (byte) 0, fechaContable, ordenContable,
                        vm.valorMovimientoId()));
            }
        }
    }

    private MovimientoData movimiento(Long id) {
        return gateway.findMovimiento(id)
                .orElseThrow(() -> new CompraNoEncontradoException("Cannot find ProveedorMovimiento " + id));
    }

    private ValorMovimientoData valorMovimiento(Long id) {
        return gateway.findValorMovimiento(id)
                .orElseThrow(() -> new CompraNoEncontradoException("Cannot find ValorMovimiento " + id));
    }

    private ValorData findValor(Integer valorId) {
        return gateway.findValor(valorId)
                .orElseThrow(() -> new CompraNoEncontradoException("Cannot find Valor " + valorId));
    }

    private static BigDecimal abs(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor.abs();
    }

    private static OffsetDateTime hoyUtc() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return now.withHour(0).withMinute(0).withSecond(0).withNano(0);
    }

    private static ValorMovimientoData conEstado(ValorMovimientoData vm, String estado) {
        return new ValorMovimientoData(vm.valorMovimientoId(), vm.valorId(), vm.fechaEmision(),
                vm.numero(), vm.bancariaIdOrigen(), vm.fechaEfectivizacion(), vm.importe(), estado,
                vm.nombreTitular(), vm.cuitTitular(), vm.reemplazo(), vm.fechaContable(),
                vm.ordenContable(), vm.letras(), vm.fechaContableAnulacion(),
                vm.ordenContableAnulacion());
    }

    private static ValorMovimientoData conContable(ValorMovimientoData vm, OffsetDateTime fechaContable,
                                                   Integer ordenContable) {
        return new ValorMovimientoData(vm.valorMovimientoId(), vm.valorId(), vm.fechaEmision(),
                vm.numero(), vm.bancariaIdOrigen(), vm.fechaEfectivizacion(), vm.importe(),
                vm.estado(), vm.nombreTitular(), vm.cuitTitular(), vm.reemplazo(), fechaContable,
                ordenContable, vm.letras(), vm.fechaContableAnulacion(),
                vm.ordenContableAnulacion());
    }

    private static ValorMovimientoData conAnulacionContable(ValorMovimientoData vm,
                                                            OffsetDateTime fechaAnulacion,
                                                            Integer ordenAnulacion) {
        return new ValorMovimientoData(vm.valorMovimientoId(), vm.valorId(), vm.fechaEmision(),
                vm.numero(), vm.bancariaIdOrigen(), vm.fechaEfectivizacion(), vm.importe(),
                vm.estado(), vm.nombreTitular(), vm.cuitTitular(), vm.reemplazo(), vm.fechaContable(),
                vm.ordenContable(), vm.letras(), fechaAnulacion, ordenAnulacion);
    }

    private static BancoMovimientoData conAnuladoSinContable(BancoMovimientoData bm) {
        return new BancoMovimientoData(bm.bancoMovimientoId(), bm.bancariaId(), bm.fecha(),
                bm.orden(), bm.tipo(), bm.numeroComprobante(), bm.concepto(), bm.importe(),
                bm.numeroCuenta(), bm.debita(), bm.fechaConciliacion(), (byte) 1, null, 0,
                bm.valorMovimientoId());
    }

    private static BancoMovimientoData conAnulado(BancoMovimientoData bm) {
        return new BancoMovimientoData(bm.bancoMovimientoId(), bm.bancariaId(), bm.fecha(),
                bm.orden(), bm.tipo(), bm.numeroComprobante(), bm.concepto(), bm.importe(),
                bm.numeroCuenta(), bm.debita(), bm.fechaConciliacion(), (byte) 1,
                bm.fechaContable(), bm.ordenContable(), bm.valorMovimientoId());
    }
}
