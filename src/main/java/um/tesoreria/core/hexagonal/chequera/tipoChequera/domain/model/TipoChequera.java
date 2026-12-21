package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model;

import java.time.LocalDateTime;

import lombok.*;
import lombok.AccessLevel;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.model.ClaseChequera;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.util.Jsonifier;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequera {
    private Integer tipoChequeraId;
    private String nombre;
    private String prefijo;
    private Integer geograficaId;
    private Integer claseChequeraId;
    private Byte imprimir;
    private Byte contado;
    private Byte multiple;
    private String emailCopia;
    private Geografica geografica;
    private ClaseChequera claseChequera;

    public String jsonify() {
        return Jsonifier.builder(this).build();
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
