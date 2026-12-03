package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;
import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.TipoPublicacionSantander;

import java.util.List;

/**
 * Arma la planilla de publicación de deuda de Santander (tipo de publicación, acuerdo de recaudación,
 * encabezado y una fila por cuota) a partir de las filas ya resueltas.
 */
public interface SantanderEfectivoFileGenerator {

    byte[] generar(List<FilaPublicacionSantander> filas, TipoPublicacionSantander tipoPublicacion);

}