package um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaMensual;

import java.util.List;

public interface CuentaMensualUseCase {
    List<CuentaMensual> findIngresosByMes(Integer anho, Integer mes);
    List<CuentaMensual> findGastosByMes(Integer anho, Integer mes);
    List<CuentaMensual> findBienesUsoByMes(Integer anho, Integer mes);
}
