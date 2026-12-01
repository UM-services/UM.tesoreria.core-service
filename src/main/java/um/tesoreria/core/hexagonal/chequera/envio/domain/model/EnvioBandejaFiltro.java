package um.tesoreria.core.hexagonal.chequera.envio.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Filtro de la bandeja de control de envíos. El lectivo es obligatorio; el resto es opcional.
 *
 * <p>La paginación es del servidor: el padrón de un lectivo puede superar las diez mil series y
 * no se envía completo al navegador.</p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnvioBandejaFiltro {

    private Integer lectivoId;
    private Integer facultadId;
    private Integer geograficaId;
    private EnvioBandejaEstado estado;
    private String texto;
    private int page;
    private int size;
}
