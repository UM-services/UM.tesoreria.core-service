package um.tesoreria.core.hexagonal.contable.asientoApertura.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.CuentaApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.EjercicioApertura;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.MovimientoApertura;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AsientoAperturaGateway {

    Optional<EjercicioApertura> findEjercicio(Integer ejercicioId);

    List<MovimientoApertura> findMovimientos(OffsetDateTime fechaContable, Integer ordenContable,
                                              Integer itemDesde, Integer debita);

    List<CuentaApertura> findCuentas(List<BigDecimal> numerosCuenta);

    Integer reservarOrden(OffsetDateTime fecha);

    void crearCabecera(OffsetDateTime fecha, Integer orden, String vinculo);

    MovimientoApertura crearLinea(OffsetDateTime fecha, Integer orden, Integer item, BigDecimal numeroCuenta,
                                  Byte debita, String concepto, BigDecimal importe);
}
