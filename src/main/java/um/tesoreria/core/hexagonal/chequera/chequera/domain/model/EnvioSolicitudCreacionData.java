package um.tesoreria.core.hexagonal.chequera.chequera.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnvioSolicitudCreacionData {

    private UUID solicitudId;
    private boolean publicar;
    private boolean yaEnviada;

}
