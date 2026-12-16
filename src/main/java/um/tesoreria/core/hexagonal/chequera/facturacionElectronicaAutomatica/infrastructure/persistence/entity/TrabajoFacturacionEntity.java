package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity;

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
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;
import um.tesoreria.core.model.Auditable;

import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "facturacion_electronica_trabajo")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrabajoFacturacionEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trabajo_id")
    private Long trabajoId;

    @Column(name = "chequera_pago_id", nullable = false, unique = true)
    private Long chequeraPagoId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private EstadoTrabajoFacturacion estado;

    @Builder.Default
    @Column(name = "intentos", nullable = false)
    private int intentos = 0;

    @Column(name = "proximo_intento")
    private OffsetDateTime proximoIntento;

    @Column(name = "lease_hasta")
    private OffsetDateTime leaseHasta;

    @Column(name = "heartbeat")
    private OffsetDateTime heartbeat;

    @Column(name = "facturacion_electronica_id")
    private Long facturacionElectronicaId;

    @Column(name = "ultimo_error_codigo", length = 50)
    private String ultimoErrorCodigo;

    @Column(name = "ultimo_error_mensaje", length = 500)
    private String ultimoErrorMensaje;

    @Column(name = "emitido")
    private OffsetDateTime emitido;
}
