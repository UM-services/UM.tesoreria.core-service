package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequeraGeografica {
    private Integer geograficaId;
    private String nombre;
    private Byte sinChequera;

    public TipoChequeraGeografica(Integer geograficaId, String nombre, Byte sinChequera) {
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
