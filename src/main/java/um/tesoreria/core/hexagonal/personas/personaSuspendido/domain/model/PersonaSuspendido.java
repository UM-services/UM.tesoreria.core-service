package um.tesoreria.core.hexagonal.personas.personaSuspendido.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaSuspendido {

    private Long personaSuspendidoId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer facultadId;
    private Integer geograficaId;
    private Byte notificado;
    private LocalDateTime created;
    private LocalDateTime updated;

    public PersonaSuspendido(Long personaSuspendidoId, BigDecimal personaId, Integer documentoId,
                             Integer facultadId, Integer geograficaId, Byte notificado) {
        this.personaSuspendidoId = personaSuspendidoId;
        this.personaId = personaId;
        this.documentoId = documentoId;
        this.facultadId = facultadId;
        this.geograficaId = geograficaId;
        this.notificado = notificado;
    }

    public String personaKey() {
        return this.personaId + "." + this.documentoId;
    }

}
