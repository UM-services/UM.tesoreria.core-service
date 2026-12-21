package um.tesoreria.core.hexagonal.contable.ejercicio.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.ejercicio.domain.model.Ejercicio;

public interface AsientoInflacionEjercicioUseCase {
    Ejercicio getEjercicioById(Integer ejercicioId);
    void updateOrdenContableResultado(Integer ejercicioId, Integer orden);
    void updateOrdenContableBienesUso(Integer ejercicioId, Integer orden);
}
