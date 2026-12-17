package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.infrastructure.persistence.entity;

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
import org.hibernate.annotations.DynamicUpdate;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaEnvio.domain.model.EstadoEnvioFacturacion;
import um.tesoreria.core.model.Auditable;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "facturacion_electronica_envio")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnvioFacturacionEntity extends Auditable {

    @Id
    @Column(name = "facturacion_electronica_id")
    private Long facturacionElectronicaId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private EstadoEnvioFacturacion estado;

    @Builder.Default
    @Column(name = "intentos", nullable = false)
    private int intentos = 0;

    @Column(name = "proximo_intento")
    private OffsetDateTime proximoIntento;

    @Column(name = "lease_hasta")
    private OffsetDateTime leaseHasta;

    @Column(name = "lease_token", length = 36)
    private String leaseToken;

    @Builder.Default
    @Column(name = "prioridad", nullable = false)
    private int prioridad = 0;

    @Column(name = "error_codigo", length = 64)
    private String errorCodigo;

    @Column(name = "error_mensaje", length = 512)
    private String errorMensaje;

    @Column(name = "enviado_at")
    private OffsetDateTime enviadoAt;
}
