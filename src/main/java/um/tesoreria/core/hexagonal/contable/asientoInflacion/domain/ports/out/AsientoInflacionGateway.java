package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CoeficienteInflacionData;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMensualInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.CuentaMovimientoInflacion;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.EjercicioInflacionData;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AsientoInflacionGateway {
    EjercicioInflacionData findEjercicio(Integer ejercicioId);
    void updateOrdenContableResultado(Integer ejercicioId, Integer orden);
    void updateOrdenContableBienesUso(Integer ejercicioId, Integer orden);
    List<CuentaMensualInflacion> findIngresosByMes(Integer anho, Integer mes);
    List<CuentaMensualInflacion> findGastosByMes(Integer anho, Integer mes);
    List<CuentaMensualInflacion> findBienesUsoByMes(Integer anho, Integer mes);
    Optional<CoeficienteInflacionData> findCoeficiente(Integer anho, Integer mes);
    void saveCoeficiente(Long coeficienteinflacionId, Integer anho, Integer mes, BigDecimal coeficiente);
    Integer reservarOrdenContable(OffsetDateTime fecha);
    void eliminarLineasAsiento(OffsetDateTime fecha, Integer orden, Integer comprobanteId);
    void eliminarCabecera(OffsetDateTime fecha, Integer orden);
    void guardarCabecera(OffsetDateTime fecha, Integer orden, String vinculo);
    void crearLinea(CuentaMovimientoInflacion linea);
}
