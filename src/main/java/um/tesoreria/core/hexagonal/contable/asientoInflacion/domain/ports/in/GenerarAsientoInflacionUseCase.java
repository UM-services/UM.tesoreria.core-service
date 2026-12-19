package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.asiento.domain.model.AsientoContableResultado;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;

public interface GenerarAsientoInflacionUseCase {

    /**
     * Calcula y graba el asiento de inflación del ejercicio en un solo paso (como el legacy). Si el
     * asiento ya existía, lo regenera sobre el mismo orden contable.
     */
    AsientoContableResultado generar(Integer ejercicioId, VarianteInflacion variante);

}