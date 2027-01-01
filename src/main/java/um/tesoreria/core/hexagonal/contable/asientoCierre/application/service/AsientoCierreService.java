package um.tesoreria.core.hexagonal.contable.asientoCierre.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.contable.asientoCierre.application.exception.AsientoCierreException;
import um.tesoreria.core.hexagonal.contable.asientoCierre.application.exception.AsientoCierreException.Codigo;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreLinea;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreResultado;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.CuentaCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.EjercicioCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.SaldoCuenta;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.VarianteCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.ports.in.AsientoCierreUseCase;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.ports.out.AsientoCierreGateway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Asientos de cierre (legacy {@code frmAsientoCierreRtdo} y {@code frmAsientoCierreActPas}):
 * recorre las cuentas de cierre, toma el saldo (debe - haber) del período y genera una línea por
 * cuenta con saldo distinto de cero, invirtiendo el sentido.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class AsientoCierreService implements AsientoCierreUseCase {

    private final AsientoCierreGateway gateway;

    @Override
    public AsientoCierreResultado preview(Integer ejercicioId, VarianteCierre variante) {
        EjercicioCierre ejercicio = ejercicio(ejercicioId);
        List<CuentaCierre> cuentas = gateway.findCuentasCierre(variante);

        OffsetDateTime desde = fecha(ejercicio.getFechaInicio());
        OffsetDateTime hasta = fecha(ejercicio.getFechaFinal());
        Map<BigDecimal, SaldoCuenta> saldos = gateway.sumarPorCuenta(desde, hasta, (byte) 0)
                .stream()
                .collect(Collectors.toMap(SaldoCuenta::numeroCuenta, suma -> suma,
                        (primera, segunda) -> new SaldoCuenta(primera.numeroCuenta(),
                                primera.debitos().add(segunda.debitos()),
                                primera.creditos().add(segunda.creditos()))));

        List<AsientoCierreLinea> lineas = new ArrayList<>();
        for (CuentaCierre cuenta : cuentas) {
            if (cuenta.numeroCuenta() == null) {
                continue;
            }
            SaldoCuenta suma = saldos.get(cuenta.numeroCuenta());
            if (suma == null) {
                continue;
            }
            BigDecimal saldo = suma.debitos().subtract(suma.creditos());
            if (saldo.signum() == 0) {
                continue;
            }
            lineas.add(new AsientoCierreLinea(cuenta.numeroCuenta(), cuenta.nombre(),
                    (byte) (saldo.signum() > 0 ? 0 : 1), saldo.abs()));
        }

        return resultado(fecha(ejercicio.getFechaFinal()), null, variante, lineas);
    }

    @Override
    @Transactional
    public AsientoCierreResultado registrar(Integer ejercicioId, VarianteCierre variante, String concepto,
                                            List<AsientoCierreLinea> lineas) {
        EjercicioCierre ejercicio = ejercicio(ejercicioId);
        if (Byte.valueOf((byte) 1).equals(ejercicio.getBloqueado())) {
            throw new AsientoCierreException(Codigo.EJERCICIO_BLOQUEADO,
                    "El ejercicio " + ejercicioId + " está bloqueado");
        }
        List<AsientoCierreLinea> validas = validarLineas(lineas);
        OffsetDateTime fecha = fecha(ejercicio.getFechaFinal());
        Integer orden = gateway.reservarOrden(fecha);

        gateway.crearCabecera(fecha, orden, variante.vinculo());
        crearLineas(fecha, orden, concepto, validas);
        return resultado(fecha, orden, variante, validas);
    }

    private void crearLineas(OffsetDateTime fecha, Integer orden, String concepto,
                             List<AsientoCierreLinea> lineas) {
        int item = 0;
        for (AsientoCierreLinea linea : lineas) {
            gateway.crearLinea(fecha, orden, ++item, linea.numeroCuenta(), linea.debita(),
                    concepto == null ? "" : concepto, linea.importe());
        }
    }

    private EjercicioCierre ejercicio(Integer ejercicioId) {
        return gateway.findEjercicio(ejercicioId)
                .orElseThrow(() -> new AsientoCierreException(Codigo.EJERCICIO_INEXISTENTE,
                        "No existe el ejercicio " + ejercicioId));
    }

    private List<AsientoCierreLinea> validarLineas(List<AsientoCierreLinea> lineas) {
        if (lineas == null || lineas.isEmpty()) {
            throw new AsientoCierreException(Codigo.SIN_LINEAS, "El asiento de cierre no tiene líneas");
        }
        for (AsientoCierreLinea linea : lineas) {
            if (linea.numeroCuenta() == null || linea.debita() == null
                    || (linea.debita() != 0 && linea.debita() != 1)
                    || linea.importe() == null || linea.importe().signum() == 0) {
                throw new AsientoCierreException(Codigo.LINEA_INVALIDA, "Línea inválida en el asiento de cierre");
            }
        }
        return lineas;
    }

    private AsientoCierreResultado resultado(OffsetDateTime fecha, Integer orden, VarianteCierre variante,
                                             List<AsientoCierreLinea> lineas) {
        BigDecimal debe = total(lineas, (byte) 1);
        BigDecimal haber = total(lineas, (byte) 0);
        return new AsientoCierreResultado(fecha, orden, variante.vinculo(), debe, haber,
                debe.compareTo(haber) == 0, lineas);
    }

    private static BigDecimal total(List<AsientoCierreLinea> lineas, byte debita) {
        return lineas.stream()
                .filter(linea -> linea.debita() != null && linea.debita() == debita)
                .map(AsientoCierreLinea::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static OffsetDateTime fecha(LocalDate fecha) {
        return fecha.atStartOfDay().atOffset(ZoneOffset.UTC);
    }
}
