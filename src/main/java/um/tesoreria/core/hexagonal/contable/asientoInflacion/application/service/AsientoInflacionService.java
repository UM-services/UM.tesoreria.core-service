package um.tesoreria.core.hexagonal.contable.asientoInflacion.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CoeficienteInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMensualInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMovimientoInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.EjercicioInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in.AsientoInflacionUseCase;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.out.AsientoInflacionGateway;
import um.tesoreria.core.util.Periodo;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AsientoInflacionService implements AsientoInflacionUseCase {

    private static final int COMPROBANTE_ASIENTO = 1;
    private static final String VINCULO = "Asiento Inflación";

    private final AsientoInflacionGateway gateway;

    @Override
    public void generateAsientoInflacionResultado(Integer ejercicioId) {
        EjercicioInflacionData ejercicio = gateway.findEjercicio(ejercicioId);
        OffsetDateTime inicio = aInicioDeDia(ejercicio.fechaInicio());
        OffsetDateTime fin = aInicioDeDia(ejercicio.fechaFinal());
        Periodo periodo = new Periodo(inicio.getYear(), inicio.getMonthValue());
        Periodo periodoFinal = new Periodo(fin.getYear(), fin.getMonthValue());

        Map<BigDecimal, CuentaMovimientoInflacion> movimientosIngresos = new HashMap<>();
        Map<BigDecimal, CuentaMovimientoInflacion> movimientosGastos = new HashMap<>();

        OffsetDateTime fechaContable = aInicioDeDia(ejercicio.fechaFinal());
        Integer ordenContable = ejercicio.ordenContableResultado();
        if (ordenContable == null || ordenContable == 0) {
            ordenContable = gateway.reservarOrdenContable(fechaContable);
        }
        gateway.updateOrdenContableResultado(ejercicioId, ordenContable);

        Integer item = 0;
        while (periodo.toPeriodo() <= periodoFinal.toPeriodo()) {
            CoeficienteInflacionData coeficiente = resolverCoeficiente(periodo);

            List<CuentaMensualInflacion> ingresos = gateway.findIngresosByMes(periodo.getAnho(), periodo.getMes());
            List<CuentaMensualInflacion> gastos = gateway.findGastosByMes(periodo.getAnho(), periodo.getMes());

            for (CuentaMensualInflacion cuentamensual : gastos) {
                if (cuentamensual.debe().compareTo(cuentamensual.haber()) != 0
                        && !cuentamensual.nombre().contains("***")) {
                    if (movimientosIngresos.get(cuentamensual.cuenta()) == null) {
                        CuentaMovimientoInflacion cuentaMovimiento = nuevaLinea(++item, fechaContable,
                                ordenContable, cuentamensual.cuenta());
                        BigDecimal importe = cuentamensual.haber().subtract(cuentamensual.debe())
                                .multiply(coeficiente.coeficiente().subtract(BigDecimal.ONE));
                        cuentaMovimiento.setImporte(importe);
                        movimientosIngresos.put(cuentamensual.cuenta(), cuentaMovimiento);
                    } else {
                        CuentaMovimientoInflacion cuentaMovimiento = movimientosIngresos.get(cuentamensual.cuenta());
                        BigDecimal importe = cuentamensual.haber().subtract(cuentamensual.debe())
                                .multiply(coeficiente.coeficiente().subtract(BigDecimal.ONE));
                        cuentaMovimiento.setImporte(cuentaMovimiento.getImporte().add(importe));
                    }
                }
            }
            for (CuentaMensualInflacion cuentamensual : ingresos) {
                if (cuentamensual.debe().compareTo(cuentamensual.haber()) != 0
                        && !cuentamensual.nombre().contains("***")) {
                    if (movimientosGastos.get(cuentamensual.cuenta()) == null) {
                        CuentaMovimientoInflacion cuentaMovimiento = nuevaLinea(++item, fechaContable,
                                ordenContable, cuentamensual.cuenta());
                        BigDecimal importe = cuentamensual.debe().subtract(cuentamensual.haber())
                                .multiply(coeficiente.coeficiente().subtract(BigDecimal.ONE));
                        cuentaMovimiento.setImporte(importe);
                        movimientosGastos.put(cuentamensual.cuenta(), cuentaMovimiento);
                    } else {
                        CuentaMovimientoInflacion cuentaMovimiento = movimientosGastos.get(cuentamensual.cuenta());
                        BigDecimal importe = cuentamensual.debe().subtract(cuentamensual.haber())
                                .multiply(coeficiente.coeficiente().subtract(BigDecimal.ONE));
                        cuentaMovimiento.setImporte(cuentaMovimiento.getImporte().add(importe));
                    }
                }
            }
            periodo.next();
        }

        borrarAsientoPropio(fechaContable, ordenContable);
        gateway.guardarCabecera(fechaContable, ordenContable, VINCULO);

        movimientosGastos.forEach((cuenta, cuentaMovimiento) -> {
            if (cuentaMovimiento.getImporte().compareTo(BigDecimal.ZERO) > 0) {
                cuentaMovimiento.setDebita((byte) 1);
            } else {
                cuentaMovimiento.setDebita((byte) 0);
            }
            cuentaMovimiento.setImporte(cuentaMovimiento.getImporte().abs());
            if (cuentaMovimiento.getImporte().compareTo(BigDecimal.ZERO) != 0) {
                gateway.crearLinea(cuentaMovimiento);
            }
        });

        movimientosIngresos.forEach((cuenta, cuentaMovimiento) -> {
            if (cuentaMovimiento.getImporte().compareTo(BigDecimal.ZERO) > 0) {
                cuentaMovimiento.setDebita((byte) 0);
            } else {
                cuentaMovimiento.setDebita((byte) 1);
            }
            cuentaMovimiento.setImporte(cuentaMovimiento.getImporte().abs());
            if (cuentaMovimiento.getImporte().compareTo(BigDecimal.ZERO) != 0) {
                gateway.crearLinea(cuentaMovimiento);
            }
        });
    }

    @Override
    public void generateAsientoInflacionBienesUso(Integer ejercicioId) {
        EjercicioInflacionData ejercicio = gateway.findEjercicio(ejercicioId);
        OffsetDateTime inicio = aInicioDeDia(ejercicio.fechaInicio());
        OffsetDateTime fin = aInicioDeDia(ejercicio.fechaFinal());
        Periodo periodo = new Periodo(inicio.getYear(), inicio.getMonthValue());
        Periodo periodofinal = new Periodo(fin.getYear(), fin.getMonthValue());

        Map<BigDecimal, CuentaMovimientoInflacion> movimientosbienesuso = new HashMap<>();
        OffsetDateTime fechacontable = aInicioDeDia(ejercicio.fechaFinal());
        Integer ordencontable = ejercicio.ordenContableBienesUso();
        if (ordencontable == null || ordencontable == 0) {
            ordencontable = gateway.reservarOrdenContable(fechacontable);
        }
        gateway.updateOrdenContableBienesUso(ejercicioId, ordencontable);

        Integer item = 0;
        while (periodo.toPeriodo() <= periodofinal.toPeriodo()) {
            CoeficienteInflacionData coeficiente = resolverCoeficiente(periodo);
            List<CuentaMensualInflacion> bienesuso = gateway.findBienesUsoByMes(periodo.getAnho(), periodo.getMes());

            for (CuentaMensualInflacion cuentamensual : bienesuso) {
                if (cuentamensual.debe().compareTo(cuentamensual.haber()) != 0
                        && !cuentamensual.nombre().contains("***")) {
                    if (movimientosbienesuso.get(cuentamensual.cuenta()) == null) {
                        CuentaMovimientoInflacion cuentaMovimiento = nuevaLinea(++item, fechacontable,
                                ordencontable, cuentamensual.cuenta());
                        BigDecimal importe = cuentamensual.haber().subtract(cuentamensual.debe())
                                .multiply(coeficiente.coeficiente().subtract(BigDecimal.ONE));
                        cuentaMovimiento.setImporte(importe);
                        movimientosbienesuso.put(cuentamensual.cuenta(), cuentaMovimiento);
                    } else {
                        CuentaMovimientoInflacion cuentaMovimiento = movimientosbienesuso.get(cuentamensual.cuenta());
                        BigDecimal importe = cuentamensual.haber().subtract(cuentamensual.debe())
                                .multiply(coeficiente.coeficiente().subtract(BigDecimal.ONE));
                        cuentaMovimiento.setImporte(cuentaMovimiento.getImporte().add(importe));
                    }
                }
            }
            periodo.next();
        }

        borrarAsientoPropio(fechacontable, ordencontable);
        gateway.guardarCabecera(fechacontable, ordencontable, VINCULO);

        movimientosbienesuso.forEach((cuenta, cuentaMovimiento) -> {
            if (cuentaMovimiento.getImporte().compareTo(BigDecimal.ZERO) > 0) {
                cuentaMovimiento.setDebita((byte) 0);
            } else {
                cuentaMovimiento.setDebita((byte) 1);
            }
            cuentaMovimiento.setImporte(cuentaMovimiento.getImporte().abs());
            if (cuentaMovimiento.getImporte().compareTo(BigDecimal.ZERO) != 0) {
                gateway.crearLinea(cuentaMovimiento);
            }
        });
    }

    private CoeficienteInflacionData resolverCoeficiente(Periodo periodo) {
        CoeficienteInflacionData coeficiente = gateway.findCoeficiente(periodo.getAnho(), periodo.getMes())
                .orElseGet(() -> new CoeficienteInflacionData(null, periodo.getAnho(), periodo.getMes(),
                        BigDecimal.ONE));
        if (coeficiente.coeficiente().compareTo(BigDecimal.ZERO) == 0) {
            gateway.saveCoeficiente(coeficiente.coeficienteinflacionId(), periodo.getAnho(), periodo.getMes(),
                    BigDecimal.ONE);
            coeficiente = new CoeficienteInflacionData(coeficiente.coeficienteinflacionId(), periodo.getAnho(),
                    periodo.getMes(), BigDecimal.ONE);
        }
        return coeficiente;
    }

    private CuentaMovimientoInflacion nuevaLinea(Integer item, OffsetDateTime fecha, Integer orden,
                                                 BigDecimal numeroCuenta) {
        return CuentaMovimientoInflacion.builder()
                .item(item).fechaContable(fecha).ordenContable(orden).numeroCuenta(numeroCuenta)
                .comprobanteId(COMPROBANTE_ASIENTO).concepto("Asiento Ajuste Inflacion").build();
    }

    private void borrarAsientoPropio(OffsetDateTime fecha, Integer orden) {
        gateway.eliminarLineasAsiento(fecha, orden, COMPROBANTE_ASIENTO);
        gateway.eliminarCabecera(fecha, orden);
    }

    private static OffsetDateTime aInicioDeDia(java.time.LocalDate dia) {
        return dia == null ? null : dia.atStartOfDay().atOffset(ZoneOffset.UTC);
    }
}
