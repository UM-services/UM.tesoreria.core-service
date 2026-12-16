package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenFacturacionAutomaticaResponse {

    private long total;
    private long pendientes;
    private long enProceso;
    private long emitidas;
    private long errorTransitorio;
    private long rechazadas;
    private long requiereRevision;
    private OffsetDateTime ultimoEmitido;
}
