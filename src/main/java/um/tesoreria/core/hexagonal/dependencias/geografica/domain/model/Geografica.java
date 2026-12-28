package um.tesoreria.core.hexagonal.dependencias.geografica.domain.model;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Geografica {
    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;

    public Geografica(Integer geograficaId, String nombre, Byte sinChequera) {
        this.geograficaId = geograficaId;
        this.nombre = nombre;
        this.sinChequera = sinChequera;
    }
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private LocalDateTime auditCreated;
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private LocalDateTime auditUpdated;

    public LocalDateTime createdAudit() {
        return auditCreated;
    }

    public LocalDateTime updatedAudit() {
        return auditUpdated;
    }

    public void setAudit(LocalDateTime created, LocalDateTime updated) {
        this.auditCreated = created;
        this.auditUpdated = updated;
    }

}
