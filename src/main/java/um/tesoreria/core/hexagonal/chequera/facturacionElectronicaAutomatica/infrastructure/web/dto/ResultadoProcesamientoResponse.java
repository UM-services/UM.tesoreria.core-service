package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoProcesamientoResponse {

    private int procesados;
    private int emitidas;
    private int rechazadas;
    private int transitorias;
    private int revision;
    private int omitidas;
    private boolean circuitOpen;
}
