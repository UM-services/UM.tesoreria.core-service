package um.tesoreria.core.hexagonal.pagos.ordenPago.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.exception.OrdenPagoValidacionException;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.model.OrdenPagoPreparado;
import um.tesoreria.core.hexagonal.pagos.ordenPago.application.service.OrdenPagoPreparador;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.model.*;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.in.CreateOrdenPagoUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoContableGateway;
import um.tesoreria.core.hexagonal.pagos.ordenPago.domain.ports.out.OrdenPagoReferenciaGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CreateOrdenPagoUseCaseImpl implements CreateOrdenPagoUseCase {

    private final OrdenPagoPreparador preparador;
    private final OrdenPagoReferenciaGateway referenciaGateway;
    private final OrdenPagoContableGateway contableGateway;

    @Override
    @Transactional
    public OrdenPagoResultado create(OrdenPagoSolicitud solicitud) {
        bloquearFacturas(solicitud);
        OrdenPagoPreparado preparado = preparador.preparar(solicitud);
        if (!preparado.errores().isEmpty()) {
            throw new OrdenPagoValidacionException(preparado.errores());
        }

        OrdenPagoContexto contexto = preparado.contexto();
        List<AsientoPropuesto> propuestos = AsientoPropuestoBuilder.buildOrdenPago(contexto, false);
        validarAsientosCuadran(AsientoPropuestoBuilder.buildOrdenPago(contexto, true));
        OffsetDateTime fecha = normalizar(solicitud.fechaComprobante());
        OffsetDateTime fechaVencimiento = solicitud.fechaVencimiento() == null
                ? fecha
                : normalizar(solicitud.fechaVencimiento());
        BigDecimal importe = preparado.totalValores();
        String vinculo = contexto.conceptoPago()
                + " - " + preparado.proveedor().getRazonSocial()
                + " (" + preparado.proveedor().getCuit() + ")";

        OrdenPagoMovimiento ordenPago = referenciaGateway.createMovimiento(OrdenPagoMovimiento.builder()
                .proveedorId(preparado.proveedor().getProveedorId())
                .nombreBeneficiario(preparado.proveedor().getRazonSocial())
                .comprobanteId(preparado.comprobante().getComprobanteId())
                .fechaComprobante(fecha)
                .fechaVencimiento(fechaVencimiento)
                .prefijo(preparado.prefijo())
                .numeroComprobante(preparado.numeroComprobante())
                .netoSinDescuento(importe)
                .descuento(BigDecimal.ZERO)
                .neto(importe)
                .importe(importe)
                .cancelado(BigDecimal.ZERO)
                .ordenContable(0)
                .concepto(solicitud.concepto())
                .conCargo(solicitud.conCargo())
                .solicitaFactura(solicitud.solicitaFactura())
                .geograficaId(solicitud.geograficaId())
                .build());
        Long proveedorMovimientoId = ordenPago.getProveedorMovimientoId();

        List<AsientoPropuesto> asientos = new ArrayList<>();
        List<Long> valorMovimientoIds = registrarValores(propuestos, solicitud, contexto, preparado,
                proveedorMovimientoId, vinculo, asientos);

        BigDecimal cancelado = registrarPagos(preparado, solicitud, fecha, proveedorMovimientoId);

        ordenPago.setCancelado(cancelado);
        referenciaGateway.updateMovimientoCancelado(proveedorMovimientoId, cancelado);

        completarAsientosPendientes(propuestos, preparado, proveedorMovimientoId, vinculo, asientos);

        return new OrdenPagoResultado(
                proveedorMovimientoId,
                preparado.prefijo(),
                preparado.numeroComprobante(),
                importe,
                cancelado,
                asientos,
                valorMovimientoIds);
    }

    private void validarAsientosCuadran(List<AsientoPropuesto> propuestos) {
        List<String> errores = new ArrayList<>();
        for (AsientoPropuesto asiento : propuestos) {
            if (!asiento.cuadra()) {
                errores.add("ERROR: Asiento NO CUADRA (" + describirOrigen(asiento)
                        + "): debe " + asiento.totalDebe().toPlainString()
                        + " / haber " + asiento.totalHaber().toPlainString()
                        + ". Revisá los artículos de la factura o las cuentas de los valores.");
            }
        }
        if (!errores.isEmpty()) {
            throw new OrdenPagoValidacionException(errores);
        }
    }

    private String describirOrigen(AsientoPropuesto asiento) {
        return asiento.origenes().stream()
                .map(origen -> origen.tipo().name().toLowerCase() + " " + origen.referenciaId())
                .collect(java.util.stream.Collectors.joining(", "));
    }

    /**
     * Serializa el acceso a las facturas con otras altas y con la eliminación de órdenes anuladas: se
     * bloquean por id ascendente, antes de leer nada (con REPEATABLE_READ una lectura común anterior
     * fijaría una instantánea vieja), para que el saldo `cancelado` que se lee, se suma y se graba sea
     * el vigente.
     */
    private void bloquearFacturas(OrdenPagoSolicitud solicitud) {
        List<OrdenPagoFactura> facturas = solicitud.facturas() == null ? List.of() : solicitud.facturas();
        List<Long> ids = facturas.stream()
                .map(OrdenPagoFactura::proveedorMovimientoId)
                .filter(java.util.Objects::nonNull)
                .toList();
        if (!ids.isEmpty()) {
            referenciaGateway.bloquearMovimientos(ids);
        }
    }

    private List<Long> registrarValores(List<AsientoPropuesto> propuestos, OrdenPagoSolicitud solicitud,
                                        OrdenPagoContexto contexto, OrdenPagoPreparado preparado,
                                        Long proveedorMovimientoId, String vinculo, List<AsientoPropuesto> asientos) {
        List<AsientoPropuesto> propuestosValor = propuestos.stream()
                .filter(asiento -> asiento.origenes().stream()
                        .anyMatch(origen -> origen.tipo() == OrigenAsiento.Tipo.VALOR))
                .toList();
        List<Long> valorMovimientoIds = new ArrayList<>();
        List<OrdenPagoValor> valores = solicitud.valores() == null ? List.of() : solicitud.valores();
        for (int i = 0; i < valores.size(); i++) {
            OrdenPagoValor valor = valores.get(i);
            AsientoPropuesto propuesto = propuestosValor.get(i);
            OffsetDateTime fechaValor = normalizar(propuesto.fechaContable());
            validarEjercicio(fechaValor);
            Integer orden = contableGateway.reservarOrdenContable(fechaValor);
            asientos.add(registrarAsiento(fechaValor, orden, vinculo, propuesto.lineas(),
                    propuesto.origenes(), proveedorMovimientoId));

            OrdenPagoTipoValor tipoValor = referenciaGateway.getValorById(valor.valorId());
            OrdenPagoValorMovimiento valorMovimiento = contableGateway.crearValorMovimiento(
                    OrdenPagoValorMovimiento.builder()
                            .valorId(valor.valorId())
                            .fechaEmision(fechaValor)
                            .numero(valor.numero() == null ? 0L : valor.numero())
                            .bancariaIdOrigen(valor.bancariaIdOrigen())
                            .fechaEfectivizacion(valor.fechaEfectivizacion())
                            .importe(valor.importe().abs())
                            .estado("Emitido")
                            .nombreTitular(nombreTitular(valor, preparado.proveedor().getOrdenCheque(),
                                    preparado.proveedor().getRazonSocial()))
                            .cuitTitular(valor.cuitTitular() == null ? "" : valor.cuitTitular())
                            .reemplazo(0L)
                            .fechaContable(fechaValor)
                            .ordenContable(orden)
                            .letras(valor.letras() == null ? "" : valor.letras())
                            .build());
            valorMovimientoIds.add(valorMovimiento.getValorMovimientoId());

            contableGateway.crearProveedorValor(proveedorMovimientoId, i + 1,
                    valorMovimiento.getValorMovimientoId());

            if (valor.bancariaIdOrigen() != null) {
                OrdenPagoBancaria bancaria = referenciaGateway.getBancariaById(valor.bancariaIdOrigen());
                contableGateway.crearBancoMovimiento(new OrdenPagoBancoMovimiento(
                        bancaria.bancariaId(),
                        fechaValor,
                        contableGateway.siguienteOrdenBanco(bancaria.bancariaId(), fechaValor),
                        tipoBanco(tipoValor.categoria()),
                        String.valueOf(valor.numero() == null ? 0L : valor.numero()),
                        vinculo,
                        valor.importe().abs(),
                        bancaria.numeroCuenta(),
                        (byte) 0,
                        null,
                        (byte) 0,
                        fechaValor,
                        orden,
                        valorMovimiento.getValorMovimientoId()));
            }
        }
        return valorMovimientoIds;
    }

    private BigDecimal registrarPagos(OrdenPagoPreparado preparado, OrdenPagoSolicitud solicitud,
                                      OffsetDateTime fecha, Long proveedorMovimientoId) {
        BigDecimal cancelado = BigDecimal.ZERO;
        List<OrdenPagoFactura> aplicados = solicitud.facturas() == null ? List.of() : solicitud.facturas();
        for (OrdenPagoFactura aplicado : aplicados) {
            if (aplicado.pago() == null || aplicado.pago().compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            boolean tieneTraza = referenciaGateway
                    .existsTrazaContableByFactura(aplicado.proveedorMovimientoId());
            contableGateway.crearProveedorPago(proveedorMovimientoId, aplicado.proveedorMovimientoId(),
                    aplicado.pago(), fecha, tieneTraza ? (byte) 0 : (byte) 1);
            cancelado = cancelado.add(aplicado.pago());

            OrdenPagoMovimiento factura = preparado.facturas().stream()
                    .filter(candidata -> candidata.getProveedorMovimientoId()
                            .equals(aplicado.proveedorMovimientoId()))
                    .findFirst()
                    .orElse(null);
            if (factura != null) {
                BigDecimal nuevoCancelado = valorAbsoluto(factura.getCancelado()).add(aplicado.pago());
                factura.setCancelado(nuevoCancelado);
                referenciaGateway.updateMovimientoCancelado(factura.getProveedorMovimientoId(), nuevoCancelado);
            }
        }
        return cancelado;
    }

    /**
     * Reconstrucción automática no destructiva: sólo crea el asiento de los hijos que no lo tienen.
     * Los hijos ya contabilizados (facturas y entregas con asiento propio) se dejan intactos, y la
     * orden de pago de proveedor no lleva asiento propio, igual que el alta legacy.
     */
    private void completarAsientosPendientes(List<AsientoPropuesto> propuestos, OrdenPagoPreparado preparado,
                                             Long proveedorMovimientoId, String vinculo,
                                             List<AsientoPropuesto> asientos) {
        for (AsientoPropuesto propuesto : propuestos) {
            if (propuesto.ordenContable() != null) {
                continue;
            }
            if (propuesto.origenes().stream().anyMatch(origen -> origen.tipo() == OrigenAsiento.Tipo.VALOR)) {
                continue;
            }
            OffsetDateTime fechaAsiento = normalizar(propuesto.fechaContable());
            validarEjercicio(fechaAsiento);
            Integer orden = contableGateway.reservarOrdenContable(fechaAsiento);
            Long proveedorMovimientoIdLinea = null;

            OrigenAsiento origen = propuesto.origenes().getFirst();
            if (origen.tipo() == OrigenAsiento.Tipo.FACTURA) {
                proveedorMovimientoIdLinea = origen.referenciaId();
                OrdenPagoMovimiento factura = preparado.facturas().stream()
                        .filter(candidata -> candidata.getProveedorMovimientoId().equals(origen.referenciaId()))
                        .findFirst()
                        .orElse(null);
                if (factura != null) {
                    factura.setFechaContable(fechaAsiento);
                    factura.setOrdenContable(orden);
                    referenciaGateway.updateMovimientoAsiento(factura.getProveedorMovimientoId(),
                            fechaAsiento, orden);
                }
            } else if (origen.tipo() == OrigenAsiento.Tipo.ENTREGA) {
                contableGateway.actualizarAsientoEntrega(origen.referenciaId(), fechaAsiento, orden);
            }

            asientos.add(registrarAsiento(fechaAsiento, orden, vinculo, propuesto.lineas(),
                    propuesto.origenes(), proveedorMovimientoIdLinea));
        }
    }

    private AsientoPropuesto registrarAsiento(OffsetDateTime fecha, Integer orden, String vinculo,
                                              List<LineaPropuesta> lineas, List<OrigenAsiento> origenes,
                                              Long proveedorMovimientoId) {
        contableGateway.crearAsiento(fecha, orden, vinculo);
        int item = 0;
        for (LineaPropuesta linea : lineas) {
            contableGateway.crearCuentaMovimiento(OrdenPagoCuentaMovimiento.builder()
                    .fechaContable(fecha)
                    .ordenContable(orden)
                    .item(++item)
                    .numeroCuenta(linea.numeroCuenta())
                    .debita(linea.debita())
                    .importe(linea.importe())
                    .comprobanteId(linea.comprobanteId())
                    .proveedorId(linea.proveedorId())
                    .concepto(linea.concepto())
                    .proveedorMovimientoId(proveedorMovimientoId)
                    .numeroAnulado(0)
                    .version(0)
                    .apertura((byte) 0)
                    .build());
        }
        return new AsientoPropuesto(fecha, orden, origenes, lineas);
    }

    private void validarEjercicio(OffsetDateTime fecha) {
        LocalDate dia = fecha.toLocalDate();
        OrdenPagoEjercicio ejercicio = referenciaGateway.findEjercicioByFecha(dia).orElse(null);
        if (ejercicio == null) {
            throw new OrdenPagoValidacionException(List.of("ERROR: No hay Ejercicio para la Fecha " + dia));
        }
        if (ejercicio.bloqueado() != null && ejercicio.bloqueado() == 1) {
            throw new OrdenPagoValidacionException(List.of("ERROR: Ejercicio BLOQUEADO"));
        }
    }

    private String tipoBanco(String categoria) {
        if (categoria == null) {
            return null;
        }
        return "Transferencia".equalsIgnoreCase(categoria) ? "Transferencias" : categoria;
    }

    private String nombreTitular(OrdenPagoValor valor, String ordenCheque, String razonSocial) {
        if (valor.nombreTitular() != null && !valor.nombreTitular().isBlank()) {
            return valor.nombreTitular().trim();
        }
        if (ordenCheque != null && !ordenCheque.isBlank()) {
            return ordenCheque.trim();
        }
        return razonSocial == null ? "" : razonSocial.trim();
    }

    private BigDecimal valorAbsoluto(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor.abs();
    }

    private OffsetDateTime normalizar(OffsetDateTime fecha) {
        return fecha.withOffsetSameInstant(ZoneOffset.UTC)
                .toLocalDate()
                .atStartOfDay()
                .atOffset(ZoneOffset.UTC);
    }
}
