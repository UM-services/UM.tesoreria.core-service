package um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.comprobante.infrastructure.web.mapper.ComprobanteDtoMapper;
import um.tesoreria.core.hexagonal.compras.proveedor.infrastructure.web.mapper.ProveedorDtoMapper;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.AnulacionComprobante;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.CompraImpresion;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.OrdenPagoImpresion;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoDetalle;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimientoResumen;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.AnulacionComprobanteResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.CompraImpresionResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.OrdenPagoImpresionResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoDetalleResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoRequest;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorMovimientoResumenResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorPagoAplicadoResponse;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.infrastructure.web.dto.ProveedorValorResponse;
import um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.web.mapper.GeograficaDtoMapper;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.PagoAplicado;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ValorAplicado;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public class ProveedorMovimientoDtoMapper {

    private final ComprobanteDtoMapper comprobanteDtoMapper;
    private final ProveedorDtoMapper proveedorDtoMapper;
    private final GeograficaDtoMapper geograficaDtoMapper;

    public ProveedorMovimientoDtoMapper(ComprobanteDtoMapper comprobanteDtoMapper, ProveedorDtoMapper proveedorDtoMapper, GeograficaDtoMapper geograficaDtoMapper) {
        this.comprobanteDtoMapper = comprobanteDtoMapper;
        this.proveedorDtoMapper = proveedorDtoMapper;
        this.geograficaDtoMapper = geograficaDtoMapper;
    }

    public ProveedorMovimiento toDomain(ProveedorMovimientoRequest request) {
        if (request == null) return null;
        return ProveedorMovimiento.builder()
                .proveedorId(request.getProveedorId())
                .nombreBeneficiario(request.getNombreBeneficiario())
                .comprobanteId(request.getComprobanteId())
                .fechaComprobante(request.getFechaComprobante())
                .fechaVencimiento(request.getFechaVencimiento())
                .prefijo(request.getPrefijo())
                .numeroComprobante(request.getNumeroComprobante())
                .netoSinDescuento(request.getNetoSinDescuento())
                .descuento(request.getDescuento())
                .neto(request.getNeto())
                .importe(request.getImporte())
                .cancelado(request.getCancelado())
                .fechaContable(request.getFechaContable())
                .ordenContable(request.getOrdenContable())
                .concepto(request.getConcepto())
                .fechaAnulacion(request.getFechaAnulacion())
                .conCargo(request.getConCargo())
                .solicitaFactura(request.getSolicitaFactura())
                .geograficaId(request.getGeograficaId())
                .build();
    }

    public ProveedorMovimientoResponse toResponse(ProveedorMovimiento domain) {
        if (domain == null) return null;
        return ProveedorMovimientoResponse.builder()
                .proveedorMovimientoId(domain.getProveedorMovimientoId())
                .proveedorId(domain.getProveedorId())
                .nombreBeneficiario(domain.getNombreBeneficiario())
                .comprobanteId(domain.getComprobanteId())
                .fechaComprobante(domain.getFechaComprobante())
                .fechaVencimiento(domain.getFechaVencimiento())
                .prefijo(domain.getPrefijo())
                .numeroComprobante(domain.getNumeroComprobante())
                .netoSinDescuento(domain.getNetoSinDescuento())
                .descuento(domain.getDescuento())
                .neto(domain.getNeto())
                .importe(domain.getImporte())
                .cancelado(domain.getCancelado())
                .fechaContable(domain.getFechaContable())
                .ordenContable(domain.getOrdenContable())
                .concepto(domain.getConcepto())
                .fechaAnulacion(domain.getFechaAnulacion())
                .conCargo(domain.getConCargo())
                .solicitaFactura(domain.getSolicitaFactura())
                .geograficaId(domain.getGeograficaId())
                .comprobante(comprobanteDtoMapper.toResponse(domain.getComprobante()))
                .proveedor(proveedorDtoMapper.toResponse(domain.getProveedor()))
                .geografica(geograficaDtoMapper.toResponse(domain.getGeografica()))
                .proveedorArticulos(domain.getProveedorArticulos() != null ? domain.getProveedorArticulos().stream().map(a -> a).collect(Collectors.toList()) : null)
                .ordenPagos(domain.getOrdenPagos() != null ? domain.getOrdenPagos().stream().map(p -> p).collect(Collectors.toList()) : null)
                .build();
    }

    public ProveedorMovimientoResumenResponse toResumen(ProveedorMovimientoResumen domain) {
        if (domain == null) return null;
        return ProveedorMovimientoResumenResponse.builder()
                .proveedorMovimientoId(domain.getProveedorMovimientoId())
                .comprobanteId(domain.getComprobanteId())
                .comprobanteDescripcion(domain.getComprobanteDescripcion())
                .ordenPago(domain.getOrdenPago())
                .numero(domain.getNumero())
                .fechaComprobante(domain.getFechaComprobante())
                .importe(domain.getImporte())
                .cancelado(domain.getCancelado())
                .saldo(domain.getSaldo())
                .fechaAnulacion(domain.getFechaAnulacion())
                .anulable(domain.getAnulable())
                .motivosNoAnulable(domain.getMotivosNoAnulable())
                .requierePrivilegioOp(domain.getRequierePrivilegioOp())
                .build();
    }

    public ProveedorMovimientoDetalleResponse toDetalle(ProveedorMovimientoDetalle domain) {
        if (domain == null) return null;
        return ProveedorMovimientoDetalleResponse.builder()
                .proveedorMovimientoId(domain.getProveedorMovimientoId())
                .tipo(domain.getTipo())
                .cabecera(toResumen(domain.getCabecera()))
                .pagos(domain.getPagos().stream().map(this::toPagoAplicado).collect(Collectors.toList()))
                .valores(domain.getValores().stream().map(this::toValor).collect(Collectors.toList()))
                .anulacion(toAnulacion(domain.getAnulacion()))
                .build();
    }

    public OrdenPagoImpresionResponse toImpresion(OrdenPagoImpresion domain) {
        if (domain == null) return null;
        return OrdenPagoImpresionResponse.builder()
                .proveedorMovimientoId(domain.getProveedorMovimientoId())
                .comprobanteDescripcion(domain.getComprobanteDescripcion())
                .numero(domain.getNumero())
                .prefijo(domain.getPrefijo())
                .numeroComprobante(domain.getNumeroComprobante())
                .fechaComprobante(domain.getFechaComprobante())
                .fechaAnulacion(domain.getFechaAnulacion())
                .concepto(domain.getConcepto())
                .nombreBeneficiario(domain.getNombreBeneficiario())
                .proveedorId(domain.getProveedorId())
                .razonSocial(domain.getRazonSocial())
                .domicilio(domain.getDomicilio())
                .cuit(domain.getCuit())
                .comprobantes(domain.getComprobantes().stream()
                        .map(c -> OrdenPagoImpresionResponse.Comprobante.builder()
                                .proveedorMovimientoId(c.proveedorMovimientoId())
                                .comprobanteDescripcion(c.comprobanteDescripcion())
                                .prefijo(c.prefijo())
                                .numeroComprobante(c.numeroComprobante())
                                .fechaComprobante(c.fechaComprobante())
                                .importe(c.importe())
                                .importeAplicado(c.importeAplicado())
                                .build())
                        .collect(Collectors.toList()))
                .totalComprobantes(domain.getTotalComprobantes())
                .valores(domain.getValores().stream().map(this::toValor).collect(Collectors.toList()))
                .totalValores(domain.getTotalValores())
                .traza(domain.getTraza().stream()
                        .map(t -> OrdenPagoImpresionResponse.Traza.builder()
                                .numeroCuenta(t.numeroCuenta())
                                .nombreCuenta(t.nombreCuenta())
                                .debe(t.debe())
                                .haber(t.haber())
                                .build())
                        .collect(Collectors.toList()))
                .totalDebe(domain.getTotalDebe())
                .totalHaber(domain.getTotalHaber())
                .build();
    }

    public CompraImpresionResponse toImpresionCompra(CompraImpresion domain) {
        if (domain == null) return null;
        return CompraImpresionResponse.builder()
                .proveedorMovimientoId(domain.getProveedorMovimientoId())
                .comprobanteDescripcion(domain.getComprobanteDescripcion())
                .numero(domain.getNumero())
                .prefijo(domain.getPrefijo())
                .numeroComprobante(domain.getNumeroComprobante())
                .fechaComprobante(domain.getFechaComprobante())
                .fechaAnulacion(domain.getFechaAnulacion())
                .concepto(domain.getConcepto())
                .proveedorId(domain.getProveedorId())
                .razonSocial(domain.getRazonSocial())
                .domicilio(domain.getDomicilio())
                .cuit(domain.getCuit())
                .importe(domain.getImporte())
                .detalle(domain.getDetalle().stream()
                        .map(d -> CompraImpresionResponse.Detalle.builder()
                                .orden(d.orden())
                                .articulo(d.articulo())
                                .concepto(d.concepto())
                                .cantidad(d.cantidad())
                                .precioUnitario(d.precioUnitario())
                                .precioFinal(d.precioFinal())
                                .build())
                        .collect(Collectors.toList()))
                .fechaContable(domain.getFechaContable())
                .ordenContable(domain.getOrdenContable())
                .asiento(domain.getAsiento().stream()
                        .map(a -> CompraImpresionResponse.Asiento.builder()
                                .numeroCuenta(a.numeroCuenta())
                                .nombreCuenta(a.nombreCuenta())
                                .debe(a.debe())
                                .haber(a.haber())
                                .build())
                        .collect(Collectors.toList()))
                .totalDebe(domain.getTotalDebe())
                .totalHaber(domain.getTotalHaber())
                .build();
    }

    private AnulacionComprobanteResponse toAnulacion(AnulacionComprobante domain) {
        if (domain == null) return null;
        return AnulacionComprobanteResponse.builder()
                .habilitada(domain.getHabilitada())
                .motivos(domain.getMotivos())
                .requierePrivilegioOp(domain.getRequierePrivilegioOp())
                .build();
    }

    private ProveedorPagoAplicadoResponse toPagoAplicado(PagoAplicado proveedorPago) {
        var ordenPago = proveedorPago.getOrdenPago();
        BigDecimal importe = ordenPago != null && ordenPago.importe() != null
                ? ordenPago.importe() : BigDecimal.ZERO;
        BigDecimal cancelado = ordenPago != null && ordenPago.cancelado() != null
                ? ordenPago.cancelado() : BigDecimal.ZERO;
        return ProveedorPagoAplicadoResponse.builder()
                .proveedorPagoId(proveedorPago.getProveedorPagoId())
                .ordenPagoId(ordenPago != null ? ordenPago.proveedorMovimientoId() : null)
                .comprobanteDescripcion(ordenPago != null && ordenPago.comprobanteDescripcion() != null
                        ? ordenPago.comprobanteDescripcion() : "")
                .numero(ordenPago != null ? numero(ordenPago.prefijo(), ordenPago.numeroComprobante()) : "")
                .fechaComprobante(ordenPago != null ? ordenPago.fechaComprobante() : null)
                .importe(importe)
                .cancelado(cancelado)
                .saldo(importe.subtract(cancelado))
                .importeAplicado(proveedorPago.getImporteAplicado())
                .build();
    }

    private ProveedorValorResponse toValor(ValorAplicado valorMovimiento) {
        return ProveedorValorResponse.builder()
                .valorMovimientoId(valorMovimiento.getValorMovimientoId())
                .concepto(Objects.toString(valorMovimiento.getConcepto(), ""))
                .numero(valorMovimiento.getNumero())
                .fechaEmision(valorMovimiento.getFechaEmision())
                .importe(valorMovimiento.getImporte())
                .nombreTitular(valorMovimiento.getNombreTitular())
                .bancaria(bancaria(valorMovimiento))
                .build();
    }

    private String bancaria(ValorAplicado valorMovimiento) {
        if (valorMovimiento.getBanco() == null && valorMovimiento.getNumeroBancaria() == null) {
            return "";
        }
        return Objects.toString(valorMovimiento.getBanco(), "") + " - "
                + Objects.toString(valorMovimiento.getNumeroBancaria(), "");
    }

    private String numero(Integer prefijo, Long numero) {
        int p = prefijo != null ? prefijo : 0;
        long n = numero != null ? numero : 0L;
        return String.format("%04d-%08d", p, n);
    }
}