package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioEventoTipo;
import um.tesoreria.core.hexagonal.chequera.envio.domain.model.EnvioSolicitudEstado;
import um.tesoreria.core.model.Auditable;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "chequera_envio_evento")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnvioEventoEntity extends Auditable {

    @Id
    @Column(name = "evento_id", nullable = false, updatable = false)
    private UUID eventoId;

    @Column(name = "solicitud_id", nullable = false, updatable = false)
    private UUID solicitudId;

    @Column(name = "chequera_id", nullable = false, updatable = false)
    private Long chequeraId;

    @Column(name = "facultad_id", nullable = false, updatable = false)
    private Integer facultadId;

    @Column(name = "tipo_chequera_id", nullable = false, updatable = false)
    private Integer tipoChequeraId;

    @Column(name = "chequera_serie_id", nullable = false, updatable = false)
    private Long chequeraSerieId;

    @Column(name = "lectivo_id", updatable = false)
    private Integer lectivoId;

    @Column(name = "job_id", updatable = false)
    private Long jobId;

    @Column(name = "origen", length = 20, nullable = false, updatable = false)
    private String origen;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", length = 20, nullable = false, updatable = false)
    private EnvioEventoTipo tipo;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 30, nullable = false, updatable = false)
    private EnvioSolicitudEstado estado;

    @Column(name = "intento", updatable = false)
    private Integer intento;

    @Column(name = "operador", length = 64, updatable = false)
    private String operador;

    @Column(name = "mensaje", length = 500, updatable = false)
    private String mensaje;

}
