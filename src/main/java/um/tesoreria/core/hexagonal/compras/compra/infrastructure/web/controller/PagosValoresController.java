package um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import um.tesoreria.core.configuration.security.RequierePermiso;
import um.tesoreria.core.hexagonal.compras.compra.application.exception.CompraNoEncontradoException;
import um.tesoreria.core.hexagonal.compras.compra.application.service.CompraService;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ComprobanteData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.MovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ProveedorData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ValorData;
import um.tesoreria.core.hexagonal.compras.compra.domain.ports.out.CompraGateway.ValorMovimientoData;
import um.tesoreria.core.hexagonal.compras.compra.infrastructure.web.dto.PagoValorRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping({"/pagos/ordenPago", "/api/tesoreria/core/pagos/ordenPago"})
@RequiredArgsConstructor
@Slf4j
public class PagosValoresController {

    private static final BigDecimal CUENTA_OBLIGACION = new BigDecimal("20101090099");
    private static final BigDecimal TOLERANCIA = new BigDecimal("0.005");

    @ExceptionHandler(CompraNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> noEncontrado(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                "status", 404,
                "error", "NO_ENCONTRADO",
                "message", String.valueOf(ex.getMessage())));
    }

    private final CompraService compraService;
    private final CompraGateway gateway;

    @PostMapping("/{proveedorMovimientoId}/valores/preview")
    @RequierePermiso(value = "pagos.valores.editar", permitirServicio = true)
    public ResponseEntity<?> preview(@PathVariable Long proveedorMovimientoId,
                                     @RequestBody List<PagoValorRequest> valores) {
        try {
            Contexto contexto = validar(proveedorMovimientoId, valores);
            return ResponseEntity.ok(preview(contexto));
        } catch (ValorInvalidoException e) {
            return errorValidacion(e.getMessage(), e.getErrores());
        }
    }

    @PostMapping("/{proveedorMovimientoId}/valores")
    @RequierePermiso(value = "pagos.valores.editar", permitirServicio = true)
    public ResponseEntity<?> agregar(@PathVariable Long proveedorMovimientoId,
                                     @RequestBody List<PagoValorRequest> valores) {
        try {
            Contexto contexto = validar(proveedorMovimientoId, valores);
            compraService.addValores(proveedorMovimientoId, contexto.valoresDominio());
            return ResponseEntity.ok(Map.of("agregado", true));
        } catch (ValorInvalidoException e) {
            return errorValidacion(e.getMessage(), e.getErrores());
        } catch (CompraNoEncontradoException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (Exception e) {
            log.debug("ERROR agregando valores a la OP {} -> {}", proveedorMovimientoId, e.getMessage());
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE);
        }
    }

    private Contexto validar(Long proveedorMovimientoId, List<PagoValorRequest> valores) {
        List<String> errores = new ArrayList<>();
        if (valores == null || valores.isEmpty()) {
            errores.add("ERROR: No hay valores para agregar");
        }
        MovimientoData ordenPago = gateway.findMovimiento(proveedorMovimientoId)
                .orElseThrow(() -> new CompraNoEncontradoException(
                        "Cannot find ProveedorMovimiento " + proveedorMovimientoId));
        ComprobanteData comprobante = ordenPago.comprobante();
        if (comprobante == null || comprobante.ordenPago() == null || comprobante.ordenPago() == 0) {
            errores.add("ERROR: El comprobante no es una orden de pago");
        }
        ProveedorData proveedor = ordenPago.proveedorId() == null ? null
                : gateway.findProveedor(ordenPago.proveedorId()).orElse(null);
        if (proveedor != null && (proveedor.numeroCuenta() == null
                || proveedor.numeroCuenta().signum() == 0)) {
            errores.add("ERROR: Proveedor SIN Cuenta Contable");
        }

        List<ValorMovimientoData> existentes = valoresExistentes(proveedorMovimientoId);
        BigDecimal totalExistente = existentes.stream()
                .filter(valor -> !"Anulado".equalsIgnoreCase(valor.estado()))
                .map(valor -> abs(valor.importe()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNuevo = (valores == null ? List.<PagoValorRequest>of() : valores).stream()
                .map(valor -> abs(valor.importe()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal total = totalExistente.add(totalNuevo);
        if (ordenPago.importe() != null
                && total.subtract(abs(ordenPago.importe())).compareTo(TOLERANCIA) > 0) {
            errores.add("ERROR: Valores EXCEDIDOS (total " + total + " > OP " + abs(ordenPago.importe()) + ")");
        }

        Set<String> vistos = new HashSet<>();
        for (PagoValorRequest valor : valores == null ? List.<PagoValorRequest>of() : valores) {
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
                if (!vistos.add(clave) || gateway.existsValorMovimientoByBanco(
                        valor.valorId(), valor.numero(), valor.bancariaIdOrigen())) {
                    errores.add("ERROR: Valor YA Emitido (" + valor.numero() + ")");
                }
            }
            try {
                ValorData tipo = gateway.findValor(valor.valorId())
                        .orElseThrow(() -> new IllegalArgumentException("Valor no encontrado"));
                BigDecimal cuenta = tipo.numeroCuenta();
                if (valor.bancariaIdOrigen() != null) {
                    BigDecimal cuentaBancaria = gateway.findBancariaNumeroCuenta(valor.bancariaIdOrigen());
                    if (cuentaBancaria != null && cuentaBancaria.signum() > 0) {
                        cuenta = cuentaBancaria;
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

    private List<ValorMovimientoData> valoresExistentes(Long proveedorMovimientoId) {
        List<Long> ids = gateway.findProveedorValoresByMovimiento(proveedorMovimientoId).stream()
                .map(pv -> pv.valorMovimientoId())
                .filter(id -> id != null)
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        List<ValorMovimientoData> result = new ArrayList<>();
        for (Long id : ids) {
            gateway.findValorMovimiento(id).ifPresent(result::add);
        }
        return result;
    }

    private Map<String, Object> preview(Contexto contexto) {
        List<Map<String, Object>> lineas = new ArrayList<>();
        BigDecimal totalDebe = BigDecimal.ZERO;
        BigDecimal totalHaber = BigDecimal.ZERO;
        BigDecimal cuentaProveedor = contexto.proveedor() != null
                && contexto.proveedor().numeroCuenta() != null
                && contexto.proveedor().numeroCuenta().signum() != 0
                ? contexto.proveedor().numeroCuenta()
                : CUENTA_OBLIGACION;
        byte debita = contexto.comprobante().debita() == null ? 0 : contexto.comprobante().debita();

        for (PagoValorRequest valor : contexto.valores()) {
            ValorData tipoValor = gateway.findValor(valor.valorId())
                    .orElseThrow(() -> new IllegalArgumentException("Valor no encontrado"));
            BigDecimal cuentaValor = tipoValor.numeroCuenta();
            if (valor.bancariaIdOrigen() != null) {
                BigDecimal cuentaBancaria = gateway.findBancariaNumeroCuenta(valor.bancariaIdOrigen());
                if (cuentaBancaria != null && cuentaBancaria.signum() > 0) {
                    cuentaValor = cuentaBancaria;
                }
            }
            BigDecimal importe = abs(valor.importe()).setScale(2, RoundingMode.HALF_UP);
            lineas.add(linea(cuentaProveedor, debita, importe, contexto.comprobante().comprobanteId(),
                    contexto.ordenPago().proveedorId()));
            lineas.add(linea(cuentaValor, (byte) (1 - debita), importe,
                    contexto.comprobante().comprobanteId(), contexto.ordenPago().proveedorId()));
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

    private ResponseEntity<Map<String, Object>> errorValidacion(String mensaje, List<String> errores) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", 422);
        body.put("error", "VALIDACION");
        body.put("message", mensaje);
        body.put("errores", errores);
        return ResponseEntity.unprocessableEntity().body(body);
    }

    private static BigDecimal abs(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor.abs();
    }

    private record Contexto(MovimientoData ordenPago, ComprobanteData comprobante, ProveedorData proveedor,
                            List<PagoValorRequest> valores) {

        List<ValorMovimientoData> valoresDominio() {
            List<ValorMovimientoData> resultado = new ArrayList<>();
            for (PagoValorRequest valor : valores == null ? List.<PagoValorRequest>of() : valores) {
                resultado.add(new ValorMovimientoData(
                        null,
                        valor.valorId(),
                        valor.fechaEmision(),
                        valor.numero() == null ? 0L : valor.numero(),
                        valor.bancariaIdOrigen(),
                        valor.fechaEfectivizacion(),
                        abs(valor.importe()),
                        "Emitido",
                        titular(valor),
                        valor.cuitTitular() == null ? "" : valor.cuitTitular(),
                        0L,
                        null,
                        null,
                        valor.letras() == null ? "" : valor.letras(),
                        null,
                        null));
            }
            return resultado;
        }

        private String titular(PagoValorRequest valor) {
            if (valor.nombreTitular() != null && !valor.nombreTitular().isBlank()) {
                return valor.nombreTitular().trim();
            }
            if (proveedor != null) {
                if (proveedor.ordenCheque() != null && !proveedor.ordenCheque().isBlank()) {
                    return proveedor.ordenCheque().trim();
                }
                if (proveedor.razonSocial() != null && !proveedor.razonSocial().isBlank()) {
                    return proveedor.razonSocial().trim();
                }
            }
            return ordenPago.nombreBeneficiario() == null ? "" : ordenPago.nombreBeneficiario().trim();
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
