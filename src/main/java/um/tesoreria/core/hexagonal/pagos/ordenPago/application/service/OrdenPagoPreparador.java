package um.tesoreria.core.hexagonal.pagos.ordenPago.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.model.OrdenPagoPreparado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.*;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoContableGateway;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoReferenciaGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Resuelve una solicitud de orden de pago contra la base y arma el contexto del motor de
 * asientos. No escribe nada: lo usan el preview, el alta y la reconstrucción de traza.
 */
@Component
@RequiredArgsConstructor
public class OrdenPagoPreparador {

    private static final BigDecimal CUENTA_OBLIGACION = new BigDecimal("20101090099");

    private final OrdenPagoReferenciaGateway referenciaGateway;
    private final OrdenPagoContableGateway contableGateway;
    private final FacturaAsientoValidator facturaAsientoValidator;

    public OrdenPagoPreparado preparar(OrdenPagoSolicitud solicitud) {
        OrdenPagoProveedor proveedor = cargarProveedor(solicitud);
        OrdenPagoComprobante comprobante = cargarComprobante(solicitud);
        OffsetDateTime fecha = normalizar(solicitud.fechaComprobante());
        if (fecha == null) {
            throw new OrdenPagoValidacionException(List.of("ERROR: Fecha NO Válida"));
        }
        OrdenPagoEjercicio ejercicio = referenciaGateway.findEjercicioByFecha(fecha.toLocalDate())
                .orElseThrow(() -> new OrdenPagoValidacionException(
                        List.of("ERROR: No hay Ejercicio para la Fecha " + fecha.toLocalDate())));
        if (ejercicio.bloqueado() != null && ejercicio.bloqueado() == 1) {
            throw new OrdenPagoValidacionException(List.of("ERROR: Ejercicio BLOQUEADO"));
        }

        List<String> errores = new ArrayList<>();
        if (proveedor.getNumeroCuenta() == null || proveedor.getNumeroCuenta().signum() == 0) {
            errores.add("ERROR: Proveedor SIN Cuenta Contable");
        }

        List<OrdenPagoFactura> facturasSolicitud = solicitud.facturas() == null ? List.of() : solicitud.facturas();
        List<OrdenPagoMovimiento> facturas = cargarFacturas(facturasSolicitud, proveedor, errores);
        BigDecimal totalFacturas = totalFacturas(facturasSolicitud);
        BigDecimal totalValores = totalValores(solicitud.valores());
        BigDecimal importe = solicitud.importe() == null ? totalValores : solicitud.importe();
        if (importe.compareTo(totalValores) != 0) {
            errores.add("ERROR: Diferencia entre VALORES y TOTAL");
        }

        Integer prefijo = ejercicio.ejercicioId();
        Long numero = resolverNumero(solicitud, comprobante, prefijo, errores);
        if (numero == null) {
            errores.add("ERROR: Número NO Válido");
        }

        List<ContextoFactura> contextoFacturas = contextoFacturas(facturas, proveedor, errores);
        List<ContextoEntrega> contextoEntregas = contextoEntregas(facturas, errores);
        validarPunterosContables(facturas, contextoFacturas, contextoEntregas, errores);
        List<ContextoValor> contextoValores = contextoValores(solicitud.valores(), errores);

        OrdenPagoContexto contexto = new OrdenPagoContexto(proveedor.getProveedorId(), comprobante.getComprobanteId(),
                comprobante.getDebita(), proveedor.getNumeroCuenta(), prefijo, numero, fecha, null,
                contextoFacturas, contextoEntregas, contextoValores);

        return new OrdenPagoPreparado(proveedor, comprobante, ejercicio, facturas, facturasSolicitud, contexto,
                totalFacturas, totalValores, prefijo, numero, errores);
    }

    /**
     * Contexto de una orden de pago ya registrada, reconstruido desde la base. Lo usa la
     * reconstrucción de traza contable: a diferencia del alta, conserva la fecha y el orden
     * de asiento que cada hijo ya tiene.
     */
    public OrdenPagoContexto contextoDe(OrdenPagoMovimiento ordenPago) {
        List<String> errores = new ArrayList<>();
        OrdenPagoProveedor proveedor = referenciaGateway.findProveedorById(ordenPago.getProveedorId())
                .orElseThrow(() -> new OrdenPagoValidacionException(List.of("ERROR: Proveedor NO Existe")));
        OrdenPagoComprobante comprobante = referenciaGateway.getComprobanteById(ordenPago.getComprobanteId());
        List<OrdenPagoPago> pagos = referenciaGateway.findPagosByPagoId(ordenPago.getProveedorMovimientoId());
        List<Long> facturaIds = pagos.stream().map(OrdenPagoPago::proveedorMovimientoIdFactura).toList();
        List<OrdenPagoMovimiento> facturas = facturaIds.isEmpty()
                ? List.of()
                : referenciaGateway.findMovimientosByIds(facturaIds);
        List<ContextoFactura> contextoFacturas = contextoFacturas(facturas, proveedor, errores).stream()
                .map(factura -> facturaValida(factura) ? factura
                        : new ContextoFactura(factura.proveedorMovimientoId(), factura.comprobanteId(),
                                factura.debita(), factura.proveedorId(), factura.importe(),
                                factura.numeroCuentaProveedor(), factura.fechaContable(), null,
                                factura.articulos()))
                .toList();
        List<ContextoEntrega> contextoEntregas = contextoEntregas(facturas, errores).stream()
                .map(entrega -> entregaValida(entrega) ? entrega
                        : new ContextoEntrega(entrega.entregaId(), entrega.comprobanteId(), entrega.debita(),
                                entrega.proveedorId(), entrega.fechaContable(), null, entrega.detalles()))
                .toList();
        return new OrdenPagoContexto(ordenPago.getProveedorId(), comprobante.getComprobanteId(),
                comprobante.getDebita(), proveedor.getNumeroCuenta(), ordenPago.getPrefijo(),
                ordenPago.getNumeroComprobante(), ordenPago.getFechaComprobante(),
                ordenPago.getProveedorMovimientoId(), contextoFacturas,
                contextoEntregas,
                contextoValoresDeBase(valoresDe(ordenPago.getProveedorMovimientoId()), errores));
    }

    /**
     * Contexto de una orden de pago directa (sin proveedor): lo usa la reconstrucción de traza
     * sobre datos ya guardados, tomando los gastos de las líneas al debe de su propio asiento.
     */
    public OrdenPagoDirectaContexto contextoDirectaDe(OrdenPagoMovimiento ordenPago, List<ContextoGasto> gastos) {
        OrdenPagoComprobante comprobante = referenciaGateway.getComprobanteById(ordenPago.getComprobanteId());
        List<String> errores = new ArrayList<>();
        List<ContextoValor> valores = contextoValoresDeBase(
                valoresDe(ordenPago.getProveedorMovimientoId()), errores);
        return new OrdenPagoDirectaContexto(comprobante.getComprobanteId(), comprobante.getDebita(),
                ordenPago.getPrefijo(), ordenPago.getNumeroComprobante(), ordenPago.getFechaComprobante(),
                ordenPago.getFechaContable(), ordenPago.getOrdenContable(),
                ordenPago.getProveedorMovimientoId(), CUENTA_OBLIGACION,
                valorAbsoluto(ordenPago.getImporte()), gastos, valores);
    }

    private void validarPunterosContables(List<OrdenPagoMovimiento> facturas,
                                          List<ContextoFactura> contextoFacturas,
                                          List<ContextoEntrega> contextoEntregas,
                                          List<String> errores) {
        Map<Long, OrdenPagoMovimiento> facturasPorId = facturas.stream()
                .filter(factura -> factura.getProveedorMovimientoId() != null)
                .collect(java.util.stream.Collectors.toMap(
                        OrdenPagoMovimiento::getProveedorMovimientoId, factura -> factura, (a, b) -> a));
        for (ContextoFactura factura : contextoFacturas) {
            if (!facturaValida(factura)) {
                OrdenPagoMovimiento movimiento = facturasPorId.get(factura.proveedorMovimientoId());
                String numero = movimiento == null ? String.valueOf(factura.proveedorMovimientoId())
                        : String.format("%04d-%08d", movimiento.getPrefijo() == null ? 0 : movimiento.getPrefijo(),
                                movimiento.getNumeroComprobante() == null ? 0L : movimiento.getNumeroComprobante());
                errores.add("ERROR: Factura " + numero + " con asiento contable inválido ("
                        + (factura.fechaContable() == null ? "sin fecha" : factura.fechaContable().toLocalDate())
                        + "/" + factura.ordenContable() + ")");
            }
        }
        for (ContextoEntrega entrega : contextoEntregas) {
            if (!entregaValida(entrega)) {
                errores.add("ERROR: Asignación de costos " + entrega.entregaId()
                        + " con asiento contable inválido");
            }
        }
    }

    private boolean facturaValida(ContextoFactura factura) {
        return factura.ordenContable() == null || factura.ordenContable() <= 0
                || facturaAsientoValidator.esValida(factura);
    }

    private boolean entregaValida(ContextoEntrega entrega) {
        return entrega.ordenContable() == null || entrega.ordenContable() <= 0
                || facturaAsientoValidator.esValida(entrega);
    }

    private List<OrdenPagoValorMovimiento> valoresDe(Long proveedorMovimientoId) {
        List<Long> ids = referenciaGateway.findProveedorValoresByMovimientoId(proveedorMovimientoId).stream()
                .map(OrdenPagoProveedorValor::valorMovimientoId)
                .toList();
        return ids.isEmpty() ? List.of() : referenciaGateway.findValorMovimientosByIds(ids);
    }

    private List<ContextoValor> contextoValoresDeBase(List<OrdenPagoValorMovimiento> valores, List<String> errores) {
        List<ContextoValor> contexto = new ArrayList<>();
        int posicion = 0;
        for (OrdenPagoValorMovimiento valor : valores) {
            OffsetDateTime fechaEmision = normalizar(valor.getFechaEmision());
            if (fechaEmision == null) {
                errores.add("ERROR: Valor SIN Fecha de Emisión");
                continue;
            }
            if (valor.getImporte() == null || valor.getImporte().signum() == 0) {
                errores.add("ERROR: Importe de Valor NO Válido");
                continue;
            }
            OrdenPagoTipoValor tipo = referenciaGateway.getValorById(valor.getValorId());
            BigDecimal contrapartida = tipo.numeroCuenta();
            if (valor.getBancariaIdOrigen() != null) {
                var bancaria = referenciaGateway.getBancariaById(valor.getBancariaIdOrigen());
                if (bancaria.numeroCuenta() != null && bancaria.numeroCuenta().signum() > 0) {
                    contrapartida = bancaria.numeroCuenta();
                }
            }
            if (contrapartida == null || contrapartida.signum() == 0) {
                errores.add("ERROR: Valor SIN Cuenta Contable (" + tipo.concepto() + ")");
                continue;
            }
            contexto.add(new ContextoValor(valor.getValorMovimientoId(), valor.getValorId(), valor.getImporte(),
                    fechaEmision, valor.getFechaContable(), valor.getOrdenContable(), contrapartida, posicion++));
        }
        return contexto;
    }

    private OrdenPagoProveedor cargarProveedor(OrdenPagoSolicitud solicitud) {
        if (solicitud.proveedorId() == null) {
            throw new OrdenPagoValidacionException(List.of("ERROR: Proveedor NO Seleccionado"));
        }
        return referenciaGateway.findProveedorById(solicitud.proveedorId())
                .orElseThrow(() -> new OrdenPagoValidacionException(
                        List.of("ERROR: Proveedor NO Existe")));
    }

    private OrdenPagoComprobante cargarComprobante(OrdenPagoSolicitud solicitud) {
        if (solicitud.comprobanteId() == null) {
            throw new OrdenPagoValidacionException(List.of("ERROR: Comprobante NO Seleccionado"));
        }
        return referenciaGateway.getComprobanteById(solicitud.comprobanteId());
    }

    private List<OrdenPagoMovimiento> cargarFacturas(List<OrdenPagoFactura> facturasSolicitud,
                                                     OrdenPagoProveedor proveedor, List<String> errores) {
        List<Long> ids = facturasSolicitud.stream()
                .filter(factura -> factura.proveedorMovimientoId() != null)
                .map(OrdenPagoFactura::proveedorMovimientoId)
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, OrdenPagoMovimiento> porId = referenciaGateway.findMovimientosByIds(ids).stream()
                .collect(Collectors.toMap(OrdenPagoMovimiento::getProveedorMovimientoId, factura -> factura));
        List<OrdenPagoMovimiento> facturas = new ArrayList<>();
        for (OrdenPagoFactura solicitud : facturasSolicitud) {
            OrdenPagoMovimiento factura = porId.get(solicitud.proveedorMovimientoId());
            if (factura == null) {
                errores.add("ERROR: Comprobante NO Existe (" + solicitud.proveedorMovimientoId() + ")");
                continue;
            }
            if (!Objects.equals(factura.getProveedorId(), proveedor.getProveedorId())) {
                errores.add("ERROR: Comprobante de OTRO Proveedor (" + factura.getPrefijo() + "-"
                        + factura.getNumeroComprobante() + ")");
                continue;
            }
            if (factura.getFechaAnulacion() != null) {
                errores.add("ERROR: Comprobante ANULADO (" + factura.getPrefijo() + "-"
                        + factura.getNumeroComprobante() + ")");
                continue;
            }
            BigDecimal pago = valorAbsoluto(solicitud.pago());
            if (pago.signum() != 0 && valorAbsoluto(factura.getCancelado()).add(pago)
                    .compareTo(valorAbsoluto(factura.getImporte())) > 0) {
                errores.add("ERROR: Comprobante " + factura.getPrefijo() + "-" + factura.getNumeroComprobante()
                        + " SIN Saldo SUFICIENTE");
            }
            facturas.add(factura);
        }
        return facturas;
    }

    private Long resolverNumero(OrdenPagoSolicitud solicitud, OrdenPagoComprobante comprobante, Integer prefijo,
                                List<String> errores) {
        Long manual = solicitud.numeroManual();
        if (manual != null && manual > 0) {
            if (referenciaGateway.existsOrdenPago(prefijo, manual)) {
                errores.add("ERROR: OP Existente");
            }
            return manual;
        }
        if (comprobante.getOrdenPago() != null && comprobante.getOrdenPago() != 0) {
            return referenciaGateway.findLastOrdenPago(prefijo)
                    .map(ultima -> ultima.getNumeroComprobante() == null ? 1L : ultima.getNumeroComprobante() + 1)
                    .orElse(1L);
        }
        if (comprobante.getAplicaPendiente() != null && comprobante.getAplicaPendiente() != 0) {
            return referenciaGateway.findLastByComprobante(prefijo, comprobante.getComprobanteId())
                    .map(ultima -> ultima.getNumeroComprobante() == null ? 1L : ultima.getNumeroComprobante() + 1)
                    .orElse(1L);
        }
        return 0L;
    }

    private List<ContextoFactura> contextoFacturas(List<OrdenPagoMovimiento> facturas,
                                                   OrdenPagoProveedor proveedor, List<String> errores) {
        List<ContextoFactura> contexto = new ArrayList<>();
        for (OrdenPagoMovimiento factura : facturas) {
            OrdenPagoComprobante comprobante = referenciaGateway.getComprobanteById(factura.getComprobanteId());
            List<ContextoArticulo> articulos = new ArrayList<>();
            for (OrdenPagoProveedorArticulo proveedorArticulo : referenciaGateway
                    .findArticulosByProveedorMovimientoId(factura.getProveedorMovimientoId())) {
                Optional<OrdenPagoArticulo> articulo = referenciaGateway.findArticuloById(
                        proveedorArticulo.articuloId());
                if (articulo.isEmpty() || articulo.get().numeroCuenta() == null) {
                    errores.add("ERROR: Artículo SIN Cuenta Contable ("
                            + proveedorArticulo.articuloId() + ")");
                    continue;
                }
                articulos.add(new ContextoArticulo(articulo.get().numeroCuenta(), proveedorArticulo.precioFinal()));
            }
            contexto.add(new ContextoFactura(factura.getProveedorMovimientoId(), factura.getComprobanteId(),
                    comprobante.getDebita(), factura.getProveedorId(), factura.getImporte(),
                    proveedor.getNumeroCuenta(), factura.getFechaContable(), factura.getOrdenContable(), articulos));
        }
        return contexto;
    }

    private List<ContextoEntrega> contextoEntregas(List<OrdenPagoMovimiento> facturas, List<String> errores) {
        List<Long> facturaIds = facturas.stream().map(OrdenPagoMovimiento::getProveedorMovimientoId).toList();
        if (facturaIds.isEmpty()) {
            return List.of();
        }
        Map<Long, OrdenPagoMovimiento> porId = facturas.stream()
                .collect(Collectors.toMap(OrdenPagoMovimiento::getProveedorMovimientoId, factura -> factura));
        Map<Integer, Byte> debitaPorComprobante = new LinkedHashMap<>();
        Map<Long, List<OrdenPagoEntregaAsignacion>> porEntrega = referenciaGateway
                .findAsignacionesByProveedorMovimientoIds(facturaIds)
                .stream()
                .filter(asignacion -> asignacion.detalle() != null && asignacion.entrega() != null)
                .collect(Collectors.groupingBy(asignacion -> asignacion.entrega().entregaId(), LinkedHashMap::new,
                        Collectors.toList()));
        List<ContextoEntrega> contexto = new ArrayList<>();
        porEntrega.forEach((entregaId, asignaciones) -> {
            OrdenPagoEntrega entrega = asignaciones.get(0).entrega();
            List<ContextoEntregaDetalle> detalles = new ArrayList<>();
            Integer proveedorId = null;
            Byte debita = 0;
            for (OrdenPagoEntregaAsignacion asignacion : asignaciones) {
                OrdenPagoEntregaDetalle detalle = asignacion.detalle();
                OrdenPagoMovimiento factura = porId.get(detalle.proveedorMovimientoId());
                if (factura == null) {
                    continue;
                }
                proveedorId = factura.getProveedorId();
                debita = debitaPorComprobante.computeIfAbsent(factura.getComprobanteId(),
                        comprobanteId -> referenciaGateway.getComprobanteById(comprobanteId).getDebita());
                Optional<OrdenPagoUbicacionArticulo> ubicacionArticulo = referenciaGateway
                        .findUbicacionArticulo(entrega.ubicacionId(), detalle.articuloId());
                Optional<OrdenPagoArticulo> articulo = referenciaGateway.findArticuloById(detalle.articuloId());
                if (articulo.isEmpty() || articulo.get().numeroCuenta() == null) {
                    errores.add("ERROR: Artículo SIN Cuenta Contable (" + detalle.articuloId() + ")");
                    continue;
                }
                BigDecimal cuentaUbicacion = ubicacionArticulo
                        .map(OrdenPagoUbicacionArticulo::numeroCuenta).orElse(null);
                String nombreUbicacion = ubicacionArticulo
                        .map(OrdenPagoUbicacionArticulo::nombreUbicacion).orElse("");
                detalles.add(new ContextoEntregaDetalle(entrega.ubicacionId(), detalle.articuloId(),
                        detalle.cantidad(), articulo.get().numeroCuenta(), cuentaUbicacion,
                        nombreUbicacion, articulo.get().nombre()));
            }
            if (!detalles.isEmpty()) {
                contexto.add(new ContextoEntrega(entregaId, null, debita, proveedorId, entrega.fechaContable(),
                        entrega.ordenContable(), detalles));
            }
        });
        return contexto;
    }

    private List<ContextoValor> contextoValores(List<OrdenPagoValor> valores, List<String> errores) {
        if (valores == null) {
            return List.of();
        }
        List<ContextoValor> contexto = new ArrayList<>();
        int posicion = 0;
        Set<String> valoresVistos = new java.util.HashSet<>();
        for (OrdenPagoValor valorSolicitud : valores) {
            OffsetDateTime fechaEmision = normalizar(valorSolicitud.fechaEmision());
            if (fechaEmision == null) {
                errores.add("ERROR: Valor SIN Fecha de Emisión");
                continue;
            }
            if (valorSolicitud.importe() == null || valorSolicitud.importe().signum() == 0) {
                errores.add("ERROR: Importe de Valor NO Válido");
                continue;
            }
            if (valorSolicitud.valorId() != null && valorSolicitud.bancariaIdOrigen() != null
                    && valorSolicitud.numero() != null && valorSolicitud.numero() > 0) {
                String clave = valorSolicitud.valorId() + "/" + valorSolicitud.numero() + "/"
                        + valorSolicitud.bancariaIdOrigen();
                if (!valoresVistos.add(clave) || contableGateway.existeValorMovimientoPorBanco(
                        valorSolicitud.valorId(), valorSolicitud.numero(), valorSolicitud.bancariaIdOrigen())) {
                    errores.add("ERROR: Valor YA Emitido (" + valorSolicitud.numero() + ")");
                }
            }
            OrdenPagoTipoValor valor = referenciaGateway.getValorById(valorSolicitud.valorId());
            BigDecimal contrapartida = valor.numeroCuenta();
            if (valorSolicitud.bancariaIdOrigen() != null) {
                var bancaria = referenciaGateway.getBancariaById(valorSolicitud.bancariaIdOrigen());
                if (bancaria.numeroCuenta() != null && bancaria.numeroCuenta().signum() > 0) {
                    contrapartida = bancaria.numeroCuenta();
                }
            }
            if (contrapartida == null || contrapartida.signum() == 0) {
                errores.add("ERROR: Valor SIN Cuenta Contable (" + valor.concepto() + ")");
                continue;
            }
            contexto.add(new ContextoValor(null, valorSolicitud.valorId(), valorSolicitud.importe(),
                    fechaEmision, null, null, contrapartida, posicion++));
        }
        return contexto;
    }

    private BigDecimal totalFacturas(List<OrdenPagoFactura> facturas) {
        return facturas.stream()
                .map(factura -> valorAbsoluto(factura.pago()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal totalValores(List<OrdenPagoValor> valores) {
        if (valores == null) {
            return BigDecimal.ZERO;
        }
        return valores.stream()
                .map(valor -> valorAbsoluto(valor.importe()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal valorAbsoluto(BigDecimal importe) {
        return importe == null ? BigDecimal.ZERO : importe.abs();
    }

    private static OffsetDateTime normalizar(OffsetDateTime fecha) {
        return fecha == null ? null
                : fecha.withOffsetSameInstant(ZoneOffset.UTC).toLocalDate().atStartOfDay().atOffset(ZoneOffset.UTC);
    }
}
