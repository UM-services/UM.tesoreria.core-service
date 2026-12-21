package um.tesoreria.core.hexagonal.contable.balance.application.service;

import lombok.RequiredArgsConstructor;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException;
import um.tesoreria.core.hexagonal.contable.balance.application.exception.MayorConsultaException.Codigo;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.EjercicioReporte;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SaldosCuenta;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosFila;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosRequest;
import um.tesoreria.core.hexagonal.contable.balance.domain.model.SumasSaldosResponse;
import um.tesoreria.core.hexagonal.contable.balance.domain.ports.out.ContabilidadReportesGateway;
import um.tesoreria.core.hexagonal.contable.balance.domain.service.BalanceFechas;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SumasSaldosService {

    private final ContabilidadReportesGateway gateway;

    public SumasSaldosResponse consultar(SumasSaldosRequest request) {
        if (request == null || request.desde() == null || request.hasta() == null) {
            throw new MayorConsultaException(Codigo.FECHAS_REQUERIDAS, "Desde y hasta son obligatorios");
        }
        if (request.desde().isAfter(request.hasta())) {
            throw new MayorConsultaException(Codigo.DESDE_POSTERIOR, "La fecha desde no puede ser posterior a hasta");
        }
        EjercicioReporte ejercicio = gateway.verifyEjercicio(request.desde(), request.hasta());
        if (ejercicio == null) {
            throw new MayorConsultaException(Codigo.FUERA_DE_EJERCICIO,
                    "Desde y hasta deben pertenecer al mismo ejercicio");
        }
        List<SumasSaldosFila> filas = filas(ejercicio, request.desde(), request.hasta());
        return new SumasSaldosResponse(request.desde(), request.hasta(), filas, totales(filas));
    }

    public List<SumasSaldosFila> filas(EjercicioReporte ejercicio, OffsetDateTime desde, OffsetDateTime hasta) {
        Map<BigDecimal, SaldosCuenta> saldos = gateway.saldosPorCuenta(ejercicio, desde, hasta);
        return gateway.findCuentasImputables().stream()
                .map(cuenta -> SumasSaldosFila.de(cuenta,
                        saldos.getOrDefault(BalanceFechas.claveCuenta(cuenta.numeroCuenta()), SaldosCuenta.VACIO)))
                .toList();
    }

    private SumasSaldosResponse.Totales totales(List<SumasSaldosFila> filas) {
        return new SumasSaldosResponse.Totales(
                suma(filas, SumasSaldosFila::inicialDebitos), suma(filas, SumasSaldosFila::inicialCreditos),
                suma(filas, SumasSaldosFila::debitos), suma(filas, SumasSaldosFila::creditos),
                suma(filas, SumasSaldosFila::saldoDeudor), suma(filas, SumasSaldosFila::saldoAcreedor));
    }

    private BigDecimal suma(List<SumasSaldosFila> filas, java.util.function.Function<SumasSaldosFila, BigDecimal> campo) {
        return filas.stream().map(campo).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
