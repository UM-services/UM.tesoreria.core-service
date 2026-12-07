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
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaMotivo;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaTareaEstado;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@Table(name = "politica_arancelaria_detalle")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PoliticaArancelariaDetalleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "detalle_id")
    private Long detalleId;

    @Column(name = "job_id", nullable = false)
    private Long jobId;

    @Column(name = "tarea_id")
    private Long tareaId;

    @Column(name = "chequera_cuota_id")
    private Long chequeraCuotaId;

    @Column(name = "cuota_key", length = 60)
    private String cuotaKey;

    @Column(name = "persona_id")
    private BigDecimal personaId;

    @Column(name = "documento_id")
    private Integer documentoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private PoliticaArancelariaTareaEstado estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo", length = 60)
    private PoliticaArancelariaMotivo motivo;

    @Column(name = "importe3_antes")
    private BigDecimal importe3Antes;

    @Column(name = "importe3_despues")
    private BigDecimal importe3Despues;

    @Column(name = "vencimiento3_antes")
    private OffsetDateTime vencimiento3Antes;

    @Column(name = "vencimiento3_despues")
    private OffsetDateTime vencimiento3Despues;

    @Column(name = "manual_antes")
    private Byte manualAntes;

    @Column(name = "manual_despues")
    private Byte manualDespues;

    @Column(name = "referencia_key", length = 60)
    private String referenciaKey;

    @Column(name = "regla", length = 20)
    private String regla;

    @Column(name = "valor_referencia")
    private BigDecimal valorReferencia;

    @Column(name = "created")
    private OffsetDateTime created;
}
