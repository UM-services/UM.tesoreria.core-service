package um.tesoreria.core.hexagonal.chequera.proceso.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/** Pedido de uno o varios procesos encadenados (un proceso por par facultad + sede). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FiltroProceso {

    private Integer lectivoId;
    private List<ParAlcance> pares;
    /**
     * Clase de chequera opcional. Sólo se admiten 2 y 5, que son las clases que publica el padrón
     * de envío ({@code vw_chequera_alta}). Si es null se emiten sólo las clases enviables.
     */
    private Integer claseChequeraId;
    private boolean soloNoEnviadas;
    private boolean codigoBarras;
    private ProcesoOrigen origen;
}
