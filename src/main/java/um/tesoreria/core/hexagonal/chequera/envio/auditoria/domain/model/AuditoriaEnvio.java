package um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

/** Historial de envío/impresión de una chequera de un documento. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaEnvio {

    private Long chequeraId;
    private Integer facultadId;
    private String facultadNombre;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private Integer lectivoId;
    private String lectivoNombre;
    private Integer geograficaId;
    private String tipoChequera;
    private String personaNombre;
    private boolean enviado;
    private String estado;
    private String solicitudEstado;
    private OffsetDateTime ultimoEnvio;
    private List<String> destinatarios;
    private List<AuditoriaEvento> eventos;

}
