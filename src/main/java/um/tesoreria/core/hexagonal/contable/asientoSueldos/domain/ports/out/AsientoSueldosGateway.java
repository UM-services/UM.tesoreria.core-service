package um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosCabecera;
import um.tesoreria.core.hexagonal.contable.asientoSueldos.domain.model.AsientoSueldosMovimiento;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface AsientoSueldosGateway {
    Optional<AsientoSueldosCabecera> findCabecera(OffsetDateTime fecha, Integer orden);

    void createCabecera(OffsetDateTime fecha, Integer orden, String vinculo);

    void updateCabecera(Long asientoId, OffsetDateTime fecha, Integer orden, String vinculo,
                        OffsetDateTime fechaContra, Integer ordenContra, Long trackId);

    void deleteCabecera(Long asientoId);

    Optional<String> deleteLineasAsiento(OffsetDateTime fecha, Integer orden, Integer comprobanteId);

    List<AsientoSueldosMovimiento> findMovimientosByAsiento(OffsetDateTime fecha, Integer orden,
                                                           Integer itemDesde, Integer debita);

    AsientoSueldosMovimiento createMovimiento(AsientoSueldosMovimiento movimiento);

    Set<BigDecimal> findCuentasExistentes(List<BigDecimal> numerosCuenta);

    Integer reservarOrdenContable(OffsetDateTime fecha);

    void registrarUsoOrdenContable(OffsetDateTime fecha, Integer orden);
}
