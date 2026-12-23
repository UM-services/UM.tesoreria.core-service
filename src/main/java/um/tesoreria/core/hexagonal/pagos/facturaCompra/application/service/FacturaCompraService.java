package um.tesoreria.core.hexagonal.pagos.facturaCompra.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.application.exception.FacturaCompraException;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.application.exception.FacturaCompraException.Codigo;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ComprobanteFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.CuentaMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompra;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraArticulo;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraArticuloDetalle;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraAsientoLinea;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraDetalle;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.FacturaCompraResultado;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorArticuloFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFactura;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.model.ProveedorMovimientoFacturaCommand;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.ports.in.FacturaCompraUseCase;
import um.tesoreria.core.hexagonal.pagos.facturaCompra.domain.ports.out.FacturaCompraGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Registro de Facturas de Compras (legacy {@code frmProvCompras} + {@code clsCtlCompras.saveCompra}
 * + {@code clsCtlArticulo.saveCompra}).
 *
 * <p>Paridad: comprobante del proveedor, artículo por artículo, factor de signo según
 * {@code comprobante.debita}, vínculo "Factura de Compra {prefijo}-{numero}", concepto de línea
 * "Fac: {prefijo}-{numero}", líneas con el {@code comprobanteId} de la factura y
 * {@code proveedor_articulo} con precios firmados. La numeración del asiento la decide el core.</p>
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class FacturaCompraService implements FacturaCompraUseCase {

    private final FacturaCompraGateway gateway;

    @Override
    @Transactional
    public FacturaCompraResultado registrar(FacturaCompra factura) {
        if (factura.fechaComprobante() == null) {
            throw new FacturaCompraException(Codigo.FECHA_INVALIDA, "La fecha del comprobante es obligatoria");
        }
        if (factura.total() == null || factura.total().signum() == 0) {
            throw new FacturaCompraException(Codigo.TOTAL_INVALIDO, "El total de la factura no puede ser 0");
        }
        List<FacturaCompraArticulo> articulos = factura.articulos() == null ? List.of() : factura.articulos();
        if (articulos.isEmpty()) {
            throw new FacturaCompraException(Codigo.ARTICULOS_INVALIDOS, "La factura no tiene artículos");
        }
        if (factura.proveedorId() == null) {
            throw new FacturaCompraException(Codigo.PROVEEDOR_INEXISTENTE, "Falta el proveedor");
        }
        if (factura.comprobanteId() == null) {
            throw new FacturaCompraException(Codigo.COMPROBANTE_INEXISTENTE,
                    "Falta el tipo de comprobante");
        }
        BigDecimal sumaArticulos = articulos.stream()
                .map(FacturaCompraArticulo::precioFinal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sumaArticulos.compareTo(factura.total()) != 0) {
            throw new FacturaCompraException(Codigo.SUMA_ARTICULOS_INVALIDA,
                    "La suma de los artículos (" + sumaArticulos + ") no coincide con el total ("
                            + factura.total() + ")");
        }

        ProveedorFactura proveedor = gateway.findProveedor(factura.proveedorId())
                .orElseThrow(() -> new FacturaCompraException(Codigo.PROVEEDOR_INEXISTENTE,
                        "No existe el proveedor " + factura.proveedorId()));
        ComprobanteFactura comprobante;
        try {
            comprobante = gateway.findComprobante(factura.comprobanteId())
                    .orElseThrow(() -> new FacturaCompraException(Codigo.COMPROBANTE_INEXISTENTE,
                            "No existe el comprobante " + factura.comprobanteId()));
        } catch (FacturaCompraException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new FacturaCompraException(Codigo.COMPROBANTE_INEXISTENTE,
                    "No existe el comprobante " + factura.comprobanteId());
        }
        if (gateway.findMovimientoByComprobante(factura.proveedorId(), factura.comprobanteId(),
                factura.prefijo(), factura.numeroComprobante()).isPresent()) {
            throw new FacturaCompraException(Codigo.FACTURA_DUPLICADA,
                    "La factura " + factura.prefijo() + "-" + factura.numeroComprobante()
                            + " del proveedor " + factura.proveedorId() + " ya existe");
        }

        OffsetDateTime fecha = normalizar(factura.fechaComprobante());
        OffsetDateTime vencimiento = normalizar(
                factura.fechaVencimiento() == null ? factura.fechaComprobante() : factura.fechaVencimiento());
        byte debita = comprobante.debita() == null ? 0 : comprobante.debita();
        BigDecimal factor = BigDecimal.valueOf(debita == 0 ? 1 : -1);
        Integer orden = gateway.reservarOrdenContable(fecha);

        BigDecimal neto = (factura.neto() == null ? factura.total() : factura.neto()).multiply(factor);
        ProveedorMovimientoFactura movimiento = gateway.createMovimiento(
                new ProveedorMovimientoFacturaCommand(
                        proveedor.proveedorId(),
                        proveedor.razonSocial(),
                        comprobante.comprobanteId(),
                        fecha,
                        vencimiento,
                        factura.prefijo() == null ? 0 : factura.prefijo(),
                        factura.numeroComprobante() == null ? 0L : factura.numeroComprobante(),
                        neto,
                        BigDecimal.ZERO,
                        neto,
                        factura.total().multiply(factor),
                        BigDecimal.ZERO,
                        fecha,
                        orden,
                        factura.concepto(),
                        (byte) 0,
                        (byte) 0,
                        factura.geograficaId()));

        String numero = formatear(movimiento.prefijo(), movimiento.numeroComprobante());
        String vinculo = "Factura de Compra " + numero;
        String conceptoLínea = "Fac: " + numero;

        if (proveedor.numeroCuenta() == null) {
            throw new FacturaCompraException(Codigo.CUENTA_FALTANTE,
                    "El proveedor " + proveedor.proveedorId() + " no tiene cuenta contable");
        }

        gateway.createAsientoHeader(fecha, orden, vinculo);
        List<CuentaMovimientoFactura> lineas = new ArrayList<>();
        int item = 0;
        lineas.add(crearLinea(movimiento, conceptoLínea, proveedor.numeroCuenta(), debita,
                factura.total(), ++item));

        int ordenArticulo = 0;
        for (FacturaCompraArticulo facturaArticulo : articulos) {
            ArticuloFactura articulo = gateway.findArticulo(facturaArticulo.articuloId())
                    .orElseThrow(() -> new FacturaCompraException(Codigo.ARTICULO_INEXISTENTE,
                            "No existe el artículo " + facturaArticulo.articuloId()));
            if (articulo.numeroCuenta() == null) {
                throw new FacturaCompraException(Codigo.CUENTA_FALTANTE,
                        "El artículo " + articulo.articuloId() + " no tiene cuenta contable");
            }
            lineas.add(crearLinea(movimiento, conceptoLínea, articulo.numeroCuenta(),
                    (byte) (1 - debita), facturaArticulo.precioFinal(), ++item));

            BigDecimal cantidad = facturaArticulo.cantidad() == null
                    ? BigDecimal.ZERO : facturaArticulo.cantidad();
            ProveedorArticuloFactura proveedorArticulo = new ProveedorArticuloFactura(
                    null,
                    movimiento.proveedorMovimientoId(),
                    ++ordenArticulo,
                    facturaArticulo.articuloId(),
                    cantidad,
                    facturaArticulo.concepto() == null ? "" : facturaArticulo.concepto(),
                    facturaArticulo.precioUnitario() == null
                            ? BigDecimal.ZERO : facturaArticulo.precioUnitario().multiply(factor),
                    facturaArticulo.precioFinal().multiply(factor),
                    Byte.valueOf((byte) 1).equals(articulo.directo()) ? cantidad : BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    null);
            gateway.saveArticulo(proveedorArticulo);
        }

        return resultado(movimiento, vinculo, lineas);
    }

    @Override
    public FacturaCompraDetalle consultar(Long proveedorMovimientoId) {
        ProveedorMovimientoFactura movimiento = gateway.findMovimientoById(proveedorMovimientoId)
                .orElseThrow(() -> new RuntimeException("ProveedorMovimiento not found: " + proveedorMovimientoId));
        return detalle(movimiento);
    }

    @Override
    public FacturaCompraDetalle consultarPorComprobante(Integer proveedorId, Integer comprobanteId,
                                                       Integer prefijo, Long numeroComprobante) {
        ProveedorMovimientoFactura movimiento = gateway
                .findMovimientoByComprobante(proveedorId, comprobanteId, prefijo, numeroComprobante)
                .orElseThrow(() -> new FacturaCompraException(Codigo.FACTURA_INEXISTENTE,
                        "No existe la factura " + prefijo + "-" + numeroComprobante
                                + " del proveedor " + proveedorId));
        return detalle(movimiento);
    }

    private FacturaCompraDetalle detalle(ProveedorMovimientoFactura movimiento) {
        Long proveedorMovimientoId = movimiento.proveedorMovimientoId();
        List<ProveedorArticuloFactura> articulos = gateway.findArticulos(proveedorMovimientoId);
        List<CuentaMovimientoFactura> lineas = movimiento.fechaContable() == null
                || movimiento.ordenContable() == null
                ? List.of()
                : gateway.findCuentaMovimientosByAsiento(movimiento.fechaContable(),
                        movimiento.ordenContable(), 0, 2).stream()
                        .filter(linea -> Objects.equals(linea.comprobanteId(), movimiento.comprobanteId()))
                        .toList();

        List<FacturaCompraArticuloDetalle> articulosDetalle = articulos.stream()
                .map(this::detalleArticulo)
                .toList();
        String comprobanteDescripcion = null;
        try {
            comprobanteDescripcion = gateway.findComprobante(movimiento.comprobanteId())
                    .map(ComprobanteFactura::descripcion)
                    .orElse(null);
        } catch (RuntimeException ignored) {
            // Comprobante ausente: el detalle sigue siendo útil.
        }

        return new FacturaCompraDetalle(
                movimiento.proveedorMovimientoId(),
                movimiento.proveedorId(),
                movimiento.nombreBeneficiario(),
                movimiento.comprobanteId(),
                comprobanteDescripcion,
                movimiento.prefijo(),
                movimiento.numeroComprobante(),
                movimiento.fechaComprobante(),
                movimiento.fechaVencimiento(),
                movimiento.neto(),
                movimiento.importe(),
                movimiento.concepto(),
                movimiento.geograficaId(),
                movimiento.fechaContable(),
                movimiento.ordenContable(),
                articulosDetalle,
                aLineas(lineas));
    }

    @Override
    public boolean existe(Integer proveedorId, Integer comprobanteId, Integer prefijo, Long numeroComprobante) {
        return gateway.findMovimientoByComprobante(proveedorId, comprobanteId, prefijo, numeroComprobante)
                .isPresent();
    }

    private CuentaMovimientoFactura crearLinea(ProveedorMovimientoFactura movimiento, String concepto,
                                               BigDecimal cuenta, byte debita, BigDecimal importe, int item) {
        return gateway.createCuentaMovimiento(new CuentaMovimientoFactura(
                null,
                movimiento.fechaContable(),
                movimiento.ordenContable(),
                item,
                cuenta,
                debita,
                movimiento.comprobanteId(),
                concepto,
                importe,
                movimiento.proveedorMovimientoId(),
                null));
    }

    private FacturaCompraArticuloDetalle detalleArticulo(ProveedorArticuloFactura articulo) {
        String nombre = articulo.articuloNombre();
        if (nombre == null && articulo.articuloId() != null) {
            nombre = gateway.findArticulo(articulo.articuloId())
                    .map(ArticuloFactura::nombre)
                    .orElse(null);
        }
        return new FacturaCompraArticuloDetalle(
                articulo.articuloId(),
                nombre,
                articulo.concepto(),
                articulo.cantidad(),
                articulo.precioUnitario(),
                articulo.precioFinal(),
                articulo.entregado(),
                articulo.asignado());
    }

    private FacturaCompraResultado resultado(ProveedorMovimientoFactura movimiento, String vinculo,
                                             List<CuentaMovimientoFactura> movimientos) {
        List<FacturaCompraAsientoLinea> lineas = aLineas(movimientos);
        BigDecimal debe = total(lineas, (byte) 1);
        BigDecimal haber = total(lineas, (byte) 0);
        return new FacturaCompraResultado(
                movimiento.proveedorMovimientoId(),
                movimiento.fechaContable(),
                movimiento.ordenContable(),
                vinculo,
                debe,
                haber,
                debe.compareTo(haber) == 0,
                lineas);
    }

    private List<FacturaCompraAsientoLinea> aLineas(List<CuentaMovimientoFactura> movimientos) {
        Map<BigDecimal, String> nombres = nombres(movimientos);
        return movimientos.stream()
                .map(movimiento -> new FacturaCompraAsientoLinea(
                        movimiento.numeroCuenta(),
                        nombre(movimiento, nombres),
                        movimiento.debita(),
                        movimiento.importe()))
                .toList();
    }

    private Map<BigDecimal, String> nombres(List<CuentaMovimientoFactura> movimientos) {
        List<BigDecimal> cuentas = movimientos.stream()
                .map(CuentaMovimientoFactura::numeroCuenta)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (cuentas.isEmpty()) {
            return Map.of();
        }
        return gateway.findCuentaNombres(cuentas);
    }

    private static String nombre(CuentaMovimientoFactura movimiento, Map<BigDecimal, String> nombres) {
        if (movimiento.cuentaNombre() != null) {
            return movimiento.cuentaNombre();
        }
        return nombres.get(movimiento.numeroCuenta());
    }

    private static BigDecimal total(List<FacturaCompraAsientoLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.debita() != null && linea.debita() == debita)
                .map(FacturaCompraAsientoLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static String formatear(Integer prefijo, Long numero) {
        return String.format("%04d-%08d", prefijo == null ? 0 : prefijo, numero == null ? 0L : numero);
    }

    private static OffsetDateTime normalizar(OffsetDateTime fecha) {
        return fecha.withOffsetSameInstant(ZoneOffset.UTC)
                .toLocalDate()
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);
    }
}
