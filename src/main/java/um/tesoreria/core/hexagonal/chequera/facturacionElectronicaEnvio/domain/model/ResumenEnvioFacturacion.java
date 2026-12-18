package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenEnvioFacturacion {

    private long total;
    private long pendientes;
    private long enviando;
    private long enviadas;
    private long errorTransitorio;
    private long errorDefinitivo;
    private long prioritarios;
    private EnvioFacturacion pendienteMasAntiguo;
    private OffsetDateTime proximoIntento;
    private OffsetDateTime ultimoEnviadoAt;
    private EnvioFacturacion ultimoError;
    private List<EnvioFacturacion> ultimosErrores;
}
