package um.tesoreria.core.hexagonal.contable.asientoCierre.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.CuentaCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.EjercicioCierre;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.SaldoCuenta;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.VarianteCierre;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AsientoCierreGateway {

    Optional<EjercicioCierre> findEjercicio(Integer ejercicioId);

    List<CuentaCierre> findCuentasCierre(VarianteCierre variante);

    List<SaldoCuenta> sumarPorCuenta(OffsetDateTime desde, OffsetDateTime hasta, Byte apertura);

    Integer reservarOrden(OffsetDateTime fecha);

    void crearCabecera(OffsetDateTime fecha, Integer orden, String vinculo);

    void crearLinea(OffsetDateTime fecha, Integer orden, Integer item, BigDecimal numeroCuenta,
                    Byte debita, String concepto, BigDecimal importe);
}
