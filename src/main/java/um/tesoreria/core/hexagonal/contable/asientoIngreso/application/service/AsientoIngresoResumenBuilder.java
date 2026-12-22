package um.tesoreria.core.hexagonal.contable.asientoIngreso.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoLinea;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoRegistro;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.AsientoIngresoResumen;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.model.CuentaIngreso;
import um.tesoreria.core.hexagonal.contable.asientoIngreso.domain.ports.out.AsientoIngresoGateway;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Arma el resumen del asiento (totales y líneas) a partir de {@code movcon} y {@code asiento}. */
@Component
@RequiredArgsConstructor
public class AsientoIngresoResumenBuilder {

    private static final int COMPROBANTE_INGRESO = 3;

    private final AsientoIngresoGateway gateway;
    private final AsientoIngresoCatalogo catalogo;

    public AsientoIngresoResumen build(OffsetDateTime fecha, Integer tipoPagoId, AsientoIngresoRegistro registro) {
        String tipoPagoNombre = catalogo.tipoPagoNombre(tipoPagoId);
        if (registro == null) {
            return AsientoIngresoResumen.builder()
                    .fecha(fecha)
                    .tipoPagoId(tipoPagoId)
                    .tipoPagoNombre(tipoPagoNombre)
                    .existe(false)
                    .totalDebe(BigDecimal.ZERO)
                    .totalHaber(BigDecimal.ZERO)
                    .cuadra(true)
                    .lineas(List.of())
                    .build();
        }

        Integer orden = registro.getOrdenContable();
        List<AsientoIngresoLinea> lineas = gateway.findMovimientos(fecha, orden, 0, 2).stream()
                .filter(movimiento -> movimiento.getComprobanteId() != null
                        && movimiento.getComprobanteId() == COMPROBANTE_INGRESO)
                .map(movimiento -> AsientoIngresoLinea.builder()
                        .numeroCuenta(movimiento.getNumeroCuenta())
                        .nombreCuenta(movimiento.getCuentaNombre())
                        .debita(movimiento.getDebita())
                        .importe(movimiento.getImporte() == null ? BigDecimal.ZERO : movimiento.getImporte())
                        .build())
                .toList();

        completarNombres(lineas);

        BigDecimal totalDebe = total(lineas, (byte) 1);
        BigDecimal totalHaber = total(lineas, (byte) 0);

        String vinculo = gateway.findAsiento(fecha, orden).map(asiento -> asiento.vinculo()).orElse(null);

        return AsientoIngresoResumen.builder()
                .fecha(fecha)
                .tipoPagoId(tipoPagoId)
                .tipoPagoNombre(tipoPagoNombre)
                .existe(true)
                .ordenContable(orden)
                .vinculo(vinculo)
                .totalDebe(totalDebe)
                .totalHaber(totalHaber)
                .cuadra(totalDebe.compareTo(totalHaber) == 0)
                .lineas(lineas)
                .build();
    }

    /**
     * Las líneas recién insertadas pueden venir de una entidad gestionada sin la asociación
     * {@code cuenta} inicializada; se completan los nombres por lote desde {@code plancta}.
     */
    private void completarNombres(List<AsientoIngresoLinea> lineas) {
        List<BigDecimal> sinNombre = lineas.stream()
                .filter(linea -> linea.getNombreCuenta() == null && linea.getNumeroCuenta() != null)
                .map(AsientoIngresoLinea::getNumeroCuenta)
                .distinct()
                .toList();
        if (sinNombre.isEmpty()) {
            return;
        }
        Map<BigDecimal, String> nombres = gateway.findCuentas(sinNombre).stream()
                .filter(cuenta -> cuenta.numeroCuenta() != null)
                .collect(Collectors.toMap(CuentaIngreso::numeroCuenta,
                        cuenta -> cuenta.nombre() == null ? "" : cuenta.nombre(),
                        (primero, segundo) -> primero));
        lineas.stream()
                .filter(linea -> linea.getNombreCuenta() == null && linea.getNumeroCuenta() != null)
                .forEach(linea -> linea.setNombreCuenta(nombres.get(linea.getNumeroCuenta())));
    }

    private static BigDecimal total(List<AsientoIngresoLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.getDebita() != null && linea.getDebita() == debita)
                .map(AsientoIngresoLinea::getImporte)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
