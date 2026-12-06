package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

/**
 * Filtro de pagos pendientes de factura por rango. Reemplaza el recorrido día por día que
 * hacía el facturador (92 requests por corrida) por una sola llamada.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PendientesFacturaRangoRequest {

    private OffsetDateTime fechaDesde;
    private OffsetDateTime fechaHasta;

}
