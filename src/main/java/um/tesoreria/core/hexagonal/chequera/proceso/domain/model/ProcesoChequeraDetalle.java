package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Proceso con el estado resumido de sus tres jobs hijos. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProcesoChequeraDetalle {

    private ProcesoChequera proceso;
    private String estadoEmision;
    private String estadoDebitos;
    private String estadoMailing;
}
