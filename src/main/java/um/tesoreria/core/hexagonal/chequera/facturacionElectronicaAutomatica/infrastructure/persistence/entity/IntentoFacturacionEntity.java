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
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoIntentoFacturacion;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "facturacion_electronica_intento")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IntentoFacturacionEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "intento_id")
    private Long intentoId;

    @Column(name = "trabajo_id", nullable = false)
    private Long trabajoId;

    @Column(name = "chequera_pago_id", nullable = false)
    private Long chequeraPagoId;

    @Column(name = "numero_intento", nullable = false)
    private int numeroIntento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", length = 20, nullable = false)
    private EstadoIntentoFacturacion estado;

    @Column(name = "numero_esperado")
    private Long numeroEsperado;

    @Column(name = "numero_comprobante")
    private Long numeroComprobante;

    @Column(name = "cae", length = 30)
    private String cae;

    @Column(name = "vencimiento_cae")
    private OffsetDateTime vencimientoCae;

    @Column(name = "resultado", length = 10)
    private String resultado;

    @Column(name = "importe", precision = 16, scale = 2)
    private BigDecimal importe;

    @Column(name = "documento", length = 20)
    private String documento;

    @Column(name = "solicitud", columnDefinition = "TEXT")
    private String solicitud;

    @Column(name = "respuesta", columnDefinition = "TEXT")
    private String respuesta;

    @Column(name = "error_codigo", length = 50)
    private String errorCodigo;

    @Column(name = "error_mensaje", length = 500)
    private String errorMensaje;

    @Column(name = "fecha_solicitud", nullable = false)
    private OffsetDateTime fechaSolicitud;

    @Column(name = "fecha_respuesta")
    private OffsetDateTime fechaRespuesta;
}
