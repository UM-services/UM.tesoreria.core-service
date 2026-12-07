package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity;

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
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaJobEstado;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "politica_arancelaria_job")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PoliticaArancelariaJobEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_id")
    private Long jobId;

    @Column(name = "lectivo_id", nullable = false)
    private Integer lectivoId;

    @Column(name = "facultad_id")
    private Integer facultadId;

    @Column(name = "geografica_id")
    private Integer geograficaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20)
    private PoliticaArancelariaJobEstado estado;

    @Builder.Default
    @Column(name = "dry_run", nullable = false)
    private boolean dryRun = true;

    @Builder.Default
    @Column(name = "plazo_dias", nullable = false)
    private int plazoDias = 10;

    @Builder.Default
    @Column(name = "alcance_importes", length = 20, nullable = false)
    private String alcanceImportes = "SOLO_TERCERO";

    @Builder.Default
    @Column(name = "usar_referencia", nullable = false)
    private boolean usarReferencia = true;

    @Builder.Default
    @Column(name = "marcar_manual", nullable = false)
    private boolean marcarManual = true;

    @Builder.Default
    @Column(name = "total_tareas")
    private int totalTareas = 0;

    @Builder.Default
    @Column(name = "tareas_ok")
    private int tareasOk = 0;

    @Builder.Default
    @Column(name = "tareas_omitidas")
    private int tareasOmitidas = 0;

    @Builder.Default
    @Column(name = "tareas_error")
    private int tareasError = 0;

    @Builder.Default
    @Column(name = "tareas_pendientes")
    private int tareasPendientes = 0;

    @Builder.Default
    @Column(name = "cuotas_evaluadas")
    private int cuotasEvaluadas = 0;

    @Builder.Default
    @Column(name = "cuotas_actualizadas")
    private int cuotasActualizadas = 0;

    @Builder.Default
    @Column(name = "cuotas_omitidas")
    private int cuotasOmitidas = 0;

    @Builder.Default
    @Column(name = "cuotas_error")
    private int cuotasError = 0;

    @Builder.Default
    @Column(name = "importe3_incremento")
    private BigDecimal importe3Incremento = BigDecimal.ZERO;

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

    @Column(name = "ultima_persona_id")
    private BigDecimal ultimaPersonaId;
}
