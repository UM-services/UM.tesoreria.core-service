package um.tesoreria.core.hexagonal.lectivo.domain.model;

import lombok.*;
import lombok.AccessLevel;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Lectivo {
    private Integer lectivoId;
    private String nombre;
    private OffsetDateTime fechaInicio;
    private OffsetDateTime fechaFinal;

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
