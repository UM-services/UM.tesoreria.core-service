package um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.AsientoInflacionResultado;
import um.tesoreria.core.hexagonal.contable.asientoInflacion.domain.model.VarianteInflacion;

/** Calcula y graba el asiento de inflación de una variante en un solo paso. */
public interface GenerarAsientoInflacionUseCase {

    AsientoInflacionResultado generar(Integer ejercicioId, VarianteInflacion variante);
}
