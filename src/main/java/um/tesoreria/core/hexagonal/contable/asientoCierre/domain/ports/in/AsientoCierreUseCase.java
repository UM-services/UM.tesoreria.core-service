package um.tesoreria.core.hexagonal.contable.asientoCierre.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreLinea;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.AsientoCierreResultado;
import um.tesoreria.core.hexagonal.contable.asientoCierre.domain.model.VarianteCierre;

import java.util.List;

public interface AsientoCierreUseCase {

    AsientoCierreResultado preview(Integer ejercicioId, VarianteCierre variante);

    AsientoCierreResultado registrar(Integer ejercicioId, VarianteCierre variante, String concepto,
                                     List<AsientoCierreLinea> lineas);
}
