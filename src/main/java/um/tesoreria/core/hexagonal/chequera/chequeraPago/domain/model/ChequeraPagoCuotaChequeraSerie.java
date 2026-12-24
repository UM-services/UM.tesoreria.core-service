package um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class ChequeraPagoCuotaChequeraSerie {

    private Long chequeraId;
    private Integer facultadId;
    private Integer tipoChequeraId;
    private Long chequeraSerieId;
    private BigDecimal personaId;
    private Integer documentoId;
    private Integer lectivoId;
    private Integer arancelTipoId;
    private Integer cursoId;
    private Byte asentado;
    private Integer geograficaId;
    private OffsetDateTime fecha;
    private Integer cuotasPagadas;
    private String observaciones;
    private Integer alternativaId;
    private Byte algoPagado;
    private Integer tipoImpresionId;
    private Byte flagPayperTic;
    private String usuarioId;
    private Byte enviado;
    private Byte retenida;
    private Long version;
    private Byte hpum;
    private BigDecimal becaPorcentaje;
    private String becaResolucion;
    private OffsetDateTime becaFecha;
    private Long becaUserId;

    private ChequeraPagoCuotaArancelTipo arancelTipo;
    private ChequeraPagoCuotaDomicilio domicilio;
    private ChequeraPagoCuotaFacultad facultad;
    private ChequeraPagoCuotaGeografica geografica;
    private ChequeraPagoCuotaLectivo lectivo;
    private ChequeraPagoCuotaSeriePersona persona;
    private ChequeraPagoCuotaTipoChequera tipoChequera;

    private int cuotasDeuda;
    private BigDecimal importeDeuda;
    private OffsetDateTime ultimoEnvio;

    @Builder.Default
    private Boolean justCreated = false;

    public String getPersonaKey() {
        return (this.personaId == null ? "null" : this.personaId.toString()) + "." + this.documentoId;
    }

    public String getFacultadKey() {
        return (this.facultadId == null ? "null" : this.facultadId.toString()) + "." + this.lectivoId + "."
                + this.geograficaId + "." + this.getPersonaKey();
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
