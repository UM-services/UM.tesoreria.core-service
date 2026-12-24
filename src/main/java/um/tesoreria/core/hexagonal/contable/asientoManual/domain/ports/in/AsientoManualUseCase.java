package um.tesoreria.core.hexagonal.contable.asientoManual.domain.ports.in;

import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualLinea;
import um.tesoreria.core.hexagonal.contable.asientoManual.domain.model.AsientoManualResultado;

import java.io.InputStream;
import java.time.OffsetDateTime;
import java.util.List;

public interface AsientoManualUseCase {

    AsientoManualResultado registrar(OffsetDateTime fecha, Integer numero, String concepto,
                                     List<AsientoManualLinea> lineas);

    AsientoManualResultado consultar(OffsetDateTime fecha, Integer orden);

    void eliminar(OffsetDateTime fecha, Integer orden);

    List<AsientoManualLinea> importar(InputStream archivo);
}
