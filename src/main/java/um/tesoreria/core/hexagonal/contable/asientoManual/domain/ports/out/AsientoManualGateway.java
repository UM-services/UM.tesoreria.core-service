package um.tesoreria.core.hexagonal.contable.asientoManual.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CabeceraManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.CuentaManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.EjercicioManual;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.MovimientoManual;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AsientoManualGateway {

    Optional<EjercicioManual> findEjercicioByFecha(LocalDate fecha);

    Optional<CabeceraManual> findCabecera(OffsetDateTime fecha, Integer orden);

    void crearCabecera(OffsetDateTime fecha, Integer orden, String vinculo);

    void eliminarCabecera(Long asientoId);

    List<MovimientoManual> findMovimientos(OffsetDateTime fecha, Integer orden, Integer itemDesde, Integer debita);

    List<CuentaManual> findCuentas(List<BigDecimal> numerosCuenta);

    MovimientoManual crearLinea(OffsetDateTime fecha, Integer orden, Integer item, BigDecimal numeroCuenta,
                                Byte debita, String concepto, BigDecimal importe);

    Optional<String> eliminarLineas(OffsetDateTime fecha, Integer orden, Integer comprobanteId);

    Integer reservarOrden(OffsetDateTime fecha);

    void registrarUso(OffsetDateTime fecha, Integer orden);
}
