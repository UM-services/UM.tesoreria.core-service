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
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "politica_arancelaria_job_tarea")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PoliticaArancelariaJobTareaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tarea_id")
    private Long tareaId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "persona_id", nullable = false)
    private BigDecimal personaId;

    @Column(name = "documento_id", nullable = false)
    private Integer documentoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20)
    private PoliticaArancelariaTareaEstado estado;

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

    @Column(name = "mensaje", length = 500)
    private String mensaje;

    @Column(name = "finalizado")
    private OffsetDateTime finalizado;
}
