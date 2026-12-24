package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraPagoCuotaTipoChequera {

    private Integer tipoChequeraId;
    private String nombre;
    private String prefijo;
    private Integer geograficaId;
    private Integer claseChequeraId;
    private Byte imprimir;
    private Byte contado;
    private Byte multiple;
    private String emailCopia;
    private ChequeraPagoCuotaGeografica geografica;
    private ChequeraPagoCuotaClaseChequera claseChequera;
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
