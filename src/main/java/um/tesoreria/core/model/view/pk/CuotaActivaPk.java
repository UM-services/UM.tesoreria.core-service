/**
 *
 */
package um.tesoreria.core.model.view.pk;

import lombok.Data;

import java.io.Serializable;

/**
 * Clave compuesta de {@code vw_cuotasActivas}. Reproduce la clave única de
 * {@code chequera_cuota}: facultad, tipo de chequera, serie, producto, alternativa y cuota.
 *
 * @author daniel
 */
@Data
public class CuotaActivaPk implements Serializable {

    private static final long serialVersionUID = 4590239810374412841L;

    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer productoId;
    private Integer alternativaId;
    private Integer cuotaId;

}
