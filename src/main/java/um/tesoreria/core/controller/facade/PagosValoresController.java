package um.tesoreria.core.controller.facade;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.comprobante.application.service.ComprobanteService;
import um.tesoreria.core.hexagonal.comprobante.domain.model.Comprobante;
import um.tesoreria.core.hexagonal.compras.proveedor.application.service.ProveedorService;
import um.tesoreria.core.hexagonal.compras.proveedor.domain.model.Proveedor;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.service.ProveedorMovimientoService;
import um.tesoreria.core.hexagonal.compras.proveedorMovimiento.domain.model.ProveedorMovimiento;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.model.Bancaria;
import um.tesoreria.core.hexagonal.contable.bancaria.domain.ports.in.GetBancariaByIdUseCase;
import um.tesoreria.core.hexagonal.pagos.ordenPago.infrastructure.web.dto.OrdenPagoValorRequest;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.application.service.ProveedorValorService;
import um.tesoreria.core.hexagonal.pagos.proveedorValor.domain.model.ProveedorValor;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.service.ValorMovimientoService;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.application.service.ValorService;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.Valor;
import um.tesoreria.core.hexagonal.pagos.valorMovimiento.domain.model.ValorMovimiento;
import um.tesoreria.core.service.facade.CompraService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Altas de valores sobre una orden de pago ya emitida (migración de {@code frmProvValor}).
 * Valida en el servidor el valor duplicado y el total de la OP, completa el titular cuando
 * viene vacío y delega el asiento en la cascada legacy de {@link CompraService#addValores}.
 */
@RestController
@RequestMapping({"/pagos/ordenPago", "/api/tesoreria/core/pagos/ordenPago"})
@RequiredArgsConstructor
@Slf4j
public class PagosValoresController {

    private static final BigDecimal CUENTA_OBLIGACION = new BigDecimal("20101090099");
    private static final BigDecimal TOLERANCIA = new BigDecimal("0.005");

    @org.springframework.web.bind.annotation.ExceptionHandler(
            um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ProveedorMovimientoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "status", 404,
                "error", "NO_ENCONTRADO",
                "message", String.valueOf(ex.getMessage())));
    }

    private final CompraService compraService;
    private final ProveedorMovimientoService proveedorMovimientoService;
    private final ProveedorValorService proveedorValorService;
    private final ValorMovimientoService valorMovimientoService;
    private final ValorService valorService;
    private final ProveedorService proveedorService;
    private final ComprobanteService comprobanteService;
    private final GetBancariaByIdUseCase getBancariaByIdUseCase;

    @PostMapping("/{proveedorMovimientoId}/valores/preview")
    @RequierePermiso("pagos.valores.editar")
    public ResponseEntity<?> preview(@PathVariable Long proveedorMovimientoId,
                                     @RequestBody List<OrdenPagoValorRequest> valores) {
        try {
            Contexto contexto = validar(proveedorMovimientoId, valores);
            return ResponseEntity.ok(preview(contexto));
        } catch (ValorInvalidoException e) {
            return errorValidacion(e.getMessage(), e.getErrores());
        }
    }

    @PostMapping("/{proveedorMovimientoId}/valores")
    @RequierePermiso("pagos.valores.editar")
    public ResponseEntity<?> agregar(@PathVariable Long proveedorMovimientoId,
                                     @RequestBody List<OrdenPagoValorRequest> valores) {
        try {
            Contexto contexto = validar(proveedorMovimientoId, valores);
            compraService.addValores(proveedorMovimientoId, contexto.aLegacy());
            return ResponseEntity.ok(Map.of("agregado", true));
        } catch (ValorInvalidoException e) {
            return errorValidacion(e.getMessage(), e.getErrores());
        } catch (um.tesoreria.core.hexagonal.compras.proveedorMovimiento.application.exception.ProveedorMovimientoException e) {
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (Exception e) {
            log.debug("ERROR agregando valores a la OP {} -> {}", proveedorMovimientoId, e.getMessage());
            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    private Contexto validar(Long proveedorMovimientoId, List<OrdenPagoValorRequest> valores) {
        List<String> errores = new ArrayList<>();
        if (valores == null || valores.isEmpty()) {
            errores.add("ERROR: No hay valores para agregar");
        }
        ProveedorMovimiento ordenPago = proveedorMovimientoService
                .findByProveedorMovimientoId(proveedorMovimientoId);
        Comprobante comprobante = comprobanteService.findByComprobanteId(ordenPago.getComprobanteId());
        if (comprobante.getOrdenPago() == null || comprobante.getOrdenPago() == 0) {
            errores.add("ERROR: El comprobante no es una orden de pago");
        }
        Proveedor proveedor = ordenPago.getProveedorId() == null
                ? null
                : proveedorService.getByProveedorId(ordenPago.getProveedorId()).orElse(null);
        if (proveedor != null && (proveedor.getNumeroCuenta() == null
                || proveedor.getNumeroCuenta().signum() == 0)) {
            errores.add("ERROR: Proveedor SIN Cuenta Contable");
        }

        List<ValorMovimiento> existentes = valoresExistentes(proveedorMovimientoId);
        BigDecimal totalExistente = existentes.stream()
                .filter(valor -> !"Anulado".equalsIgnoreCase(valor.estado()))
                .map(valor -> abs(valor.importe()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNuevo = (valores == null ? List.<OrdenPagoValorRequest>of() : valores).stream()
                .map(valor -> abs(valor.importe()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal total = totalExistente.add(totalNuevo);
        if (ordenPago.getImporte() != null
                && total.subtract(abs(ordenPago.getImporte())).compareTo(TOLERANCIA) > 0) {
            errores.add("ERROR: Valores EXCEDIDOS (total " + total + " > OP " + abs(ordenPago.getImporte()) + ")");
        }

        Set<String> vistos = new HashSet<>();
        for (OrdenPagoValorRequest valor : valores == null ? List.<OrdenPagoValorRequest>of() : valores) {
            if (valor.valorId() == null) {
                errores.add("ERROR: Valor NO Seleccionado");
                continue;
            }
            if (valor.importe() == null || valor.importe().signum() == 0) {
                errores.add("ERROR: Importe de Valor NO Válido");
            }
            if (valor.valorId() != null && valor.bancariaIdOrigen() != null && valor.numero() != null
                    && valor.numero() > 0) {
                String clave = valor.valorId() + "/" + valor.numero() + "/" + valor.bancariaIdOrigen();
                if (!vistos.add(clave) || valorMovimientoService.existsByBanco(
                        valor.valorId(), valor.numero(), valor.bancariaIdOrigen())) {
                    errores.add("ERROR: Valor YA Emitido (" + valor.numero() + ")");
                }
            }
            try {
                Valor tipo = valorService.getValorById(valor.valorId());
                BigDecimal cuenta = tipo.numeroCuenta();
                if (valor.bancariaIdOrigen() != null) {
                    Bancaria bancaria = getBancariaByIdUseCase.getBancariaById(valor.bancariaIdOrigen());
                    if (bancaria.getNumeroCuenta() != null && bancaria.getNumeroCuenta().signum() > 0) {
                        cuenta = bancaria.getNumeroCuenta();
                    }
                }
                if (cuenta == null || cuenta.signum() == 0) {
                    errores.add("ERROR: Valor SIN Cuenta Contable (" + tipo.concepto() + ")");
                }
            } catch (RuntimeException e) {
                errores.add("ERROR: Valor NO Válido (" + valor.valorId() + ")");
            }
        }

        if (!errores.isEmpty()) {
            throw new ValorInvalidoException("La validación de valores encontró errores", errores);
        }
        return new Contexto(ordenPago, comprobante, proveedor, valores);
    }

    private List<ValorMovimiento> valoresExistentes(Long proveedorMovimientoId) {
        List<Long> ids = proveedorValorService.findAllByProveedorMovimientoId(proveedorMovimientoId).stream()
                .map(ProveedorValor::valorMovimientoId)
                .filter(id -> id != null)
                .toList();
        return ids.isEmpty() ? List.of() : valorMovimientoService.findAllByIdIn(ids);
    }

    private Map<String, Object> preview(Contexto contexto) {
        List<Map<String, Object>> lineas = new ArrayList<>();
        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        BigDecimal cuentaProveedor = contexto.proveedor() != null
                && contexto.proveedor().getNumeroCuenta() != null
                && contexto.proveedor().getNumeroCuenta().signum() != 0
                ? contexto.proveedor().getNumeroCuenta()
                : CUENTA_OBLIGACION;
        byte debita = contexto.comprobante().getDebita() == null ? 0 : contexto.comprobante().getDebita();

        for (OrdenPagoValorRequest valor : contexto.valores()) {
            Valor tipoValor = valorService.getValorById(valor.valorId());
            BigDecimal cuentaValor = tipoValor.numeroCuenta();
            if (valor.bancariaIdOrigen() != null) {
                Bancaria bancaria = getBancariaByIdUseCase.getBancariaById(valor.bancariaIdOrigen());
                if (bancaria.getNumeroCuenta() != null && bancaria.getNumeroCuenta().signum() > 0) {
                    cuentaValor = bancaria.getNumeroCuenta();
                }
            }
            BigDecimal importe = abs(valor.importe()).setScale(2, RoundingMode.HALF_UP);
            lineas.add(linea(cuentaProveedor, debita, importe, contexto.comprobante().getComprobanteId(),
                    contexto.ordenPago().getProveedorId()));
            lineas.add(linea(cuentaValor, (byte) (1 - debita), importe,
                    contexto.comprobante().getComprobanteId(), contexto.ordenPago().getProveedorId()));
            totalDebe = totalDebe.add(importe);
            totalHaber = totalHaber.add(importe);
        }

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("lineas", lineas);
        respuesta.put("totalDebe", totalDebe);
        respuesta.put("totalHaber", totalHaber);
        respuesta.put("cuadra", totalDebe.compareTo(totalHaber) == 0);
        return respuesta;
    }

    private Map<String, Object> linea(BigDecimal numeroCuenta, byte debita, BigDecimal importe,
                                      Integer comprobanteId, Integer proveedorId) {
        Map<String, Object> linea = new LinkedHashMap<>();
        linea.put("numeroCuenta", numeroCuenta);
        linea.put("debita", debita);
        linea.put("importe", importe);
        linea.put("comprobanteId", comprobanteId);
        linea.put("proveedorId", proveedorId);
        return linea;
    }

    private ResponseEntity<Map<String, Object>> errorValidacion(String mensaje, List<String> errores) {        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 422);
        body.put("error", "VALIDACION");
        body.put("message", mensaje);
        body.put("errores", errores);
        return ResponseEntity.unprocessableEntity().body(body);
    }

    private static BigDecimal abs(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor.abs();
    }

    private record Contexto(ProveedorMovimiento ordenPago, Comprobante comprobante, Proveedor proveedor,
                            List<OrdenPagoValorRequest> valores) {

        List<um.tesoreria.core.kotlin.model.ValorMovimiento> aLegacy() {
            List<um.tesoreria.core.kotlin.model.ValorMovimiento> resultado = new ArrayList<>();
            for (OrdenPagoValorRequest valor : valores == null ? List.<OrdenPagoValorRequest>of() : valores) {
                um.tesoreria.core.kotlin.model.ValorMovimiento legacy =
                        new um.tesoreria.core.kotlin.model.ValorMovimiento();
                legacy.setValorId(valor.valorId());
                legacy.setFechaEmision(valor.fechaEmision());
                legacy.setNumero(valor.numero() == null ? 0L : valor.numero());
                legacy.setBancariaIdOrigen(valor.bancariaIdOrigen());
                legacy.setFechaEfectivizacion(valor.fechaEfectivizacion());
                legacy.setImporte(abs(valor.importe()));
                legacy.setEstado("Emitido");
                legacy.setNombreTitular(titular(valor));
                legacy.setCuitTitular(valor.cuitTitular() == null ? "" : valor.cuitTitular());
                legacy.setLetras(valor.letras() == null ? "" : valor.letras());
                resultado.add(legacy);
            }
            return resultado;
        }

        private String titular(OrdenPagoValorRequest valor) {
            if (valor.nombreTitular() != null && !valor.nombreTitular().isBlank()) {
                return valor.nombreTitular().trim();
            }
            if (proveedor != null) {
                if (proveedor.getOrdenCheque() != null && !proveedor.getOrdenCheque().isBlank()) {
                    return proveedor.getOrdenCheque().trim();
                }
                if (proveedor.getRazonSocial() != null && !proveedor.getRazonSocial().isBlank()) {
                    return proveedor.getRazonSocial().trim();
                }
            }
            return ordenPago.getNombreBeneficiario() == null ? "" : ordenPago.getNombreBeneficiario().trim();
        }
    }

    private static class ValorInvalidoException extends RuntimeException {
        private final List<String> errores;

        ValorInvalidoException(String message, List<String> errores) {
            super(message);
            this.errores = errores;
        }

        List<String> getErrores() {
            return errores;
        }
    }
}
