package um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.ports.out;

import um.tesoreria.core.hexagonal.cobranza.generacionArchivo.domain.model.FilaPublicacionSantander;

import java.util.List;

/**
 * Arma la tabla de publicación de deuda de Santander (encabezado y una fila por cuota) a partir de las
 * filas ya resueltas. No incluye la cabecera de la guía (tipo de publicación y acuerdo).
 */
public interface SantanderEfectivoFileGenerator {

    byte[] generar(List<FilaPublicacionSantander> filas);

}