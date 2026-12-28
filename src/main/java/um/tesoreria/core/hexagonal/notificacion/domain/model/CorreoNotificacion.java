package um.tesoreria.core.hexagonal.notificacion.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CorreoNotificacion {

    @Builder.Default
    private String remitente = "NOTIFICACION";
    @Builder.Default
    private List<String> para = new ArrayList<>();
    private String replyTo;
    private String asunto;
    private String cuerpo;
    private String referenciaTipo;
    private String referenciaId;

}
