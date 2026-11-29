package um.tesoreria.core.hexagonal.chequera.proceso.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoEstado;
import um.tesoreria.core.hexagonal.chequera.proceso.domain.model.ProcesoOrigen;
import um.tesoreria.core.model.Auditable;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "chequera_proceso")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcesoChequeraEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "proceso_id")
    private Long procesoId;

    @Column(name = "lectivo_id", nullable = false)
    private Integer lectivoId;

    @Column(name = "facultad_id", nullable = false)
    private Integer facultadId;

    @Column(name = "geografica_id", nullable = false)
    private Integer geograficaId;

    @Column(name = "clase_chequera_id")
    private Integer claseChequeraId;

    @Enumerated(EnumType.STRING)
    @Column(name = "origen", length = 20, nullable = false)
    private ProcesoOrigen origen;

    @Column(name = "solo_no_enviadas", nullable = false)
    private boolean soloNoEnviadas;

    @Column(name = "codigo_barras", nullable = false)
    private boolean codigoBarras;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private ProcesoEstado estado;

    @Column(name = "job_emision_id")
    private Long jobEmisionId;

    @Column(name = "job_debitos_id")
    private Long jobDebitosId;

    @Column(name = "job_mailing_id")
    private Long jobMailingId;

    @Builder.Default
    @Column(name = "total_borradores")
    private int totalBorradores = 0;

    @Builder.Default
    @Column(name = "emitidas_ok")
    private int emitidasOk = 0;

    @Builder.Default
    @Column(name = "emitidas_omitidas")
    private int emitidasOmitidas = 0;

    @Builder.Default
    @Column(name = "emitidas_error")
    private int emitidasError = 0;

    @Builder.Default
    @Column(name = "debitos_ok")
    private int debitosOk = 0;

    @Builder.Default
    @Column(name = "debitos_error")
    private int debitosError = 0;

    @Builder.Default
    @Column(name = "enviadas_ok")
    private int enviadasOk = 0;

    @Builder.Default
    @Column(name = "enviadas_omitidas")
    private int enviadasOmitidas = 0;

    @Builder.Default
    @Column(name = "enviadas_error")
    private int enviadasError = 0;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "usuario_login", length = 50)
    private String usuarioLogin;

    @Column(name = "heartbeat")
    private OffsetDateTime heartbeat;

    @Column(name = "iniciado")
    private OffsetDateTime iniciado;

    @Column(name = "finalizado")
    private OffsetDateTime finalizado;

    @Column(name = "mensaje", length = 500)
    private String mensaje;
}
