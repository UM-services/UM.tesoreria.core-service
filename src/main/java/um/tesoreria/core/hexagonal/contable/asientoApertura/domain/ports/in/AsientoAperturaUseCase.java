package um.tesoreria.core.hexagonal.contable.asientoApertura.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaLinea;
import um.tesoreria.core.hexagonal.contable.asientoApertura.domain.model.AsientoAperturaResultado;

import java.util.List;

public interface AsientoAperturaUseCase {

    AsientoAperturaResultado preview(Integer ejercicioId, Integer referencia);

    AsientoAperturaResultado registrar(Integer ejercicioId, String concepto, List<AsientoAperturaLinea> lineas);
}
