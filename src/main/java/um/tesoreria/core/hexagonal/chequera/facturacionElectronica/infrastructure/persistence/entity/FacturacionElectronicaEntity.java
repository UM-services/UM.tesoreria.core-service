package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "facturacion_electronica")
public class FacturacionElectronicaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "facturacion_electronica_id")
    private Long facturacionElectronicaId;

    @Column(name = "chequera_pago_id")
    private Long chequeraPagoId;

    @Column(name = "comprobante_id")
    private Integer comprobanteId;

    @Column(name = "numero_comprobante")
    private Long numeroComprobante;

    @Column(name = "persona_id")
    private BigDecimal personaId;

    @Column(name = "tipo_documento")
    private String tipoDocumento;

    @Column(name = "apellido")
    private String apellido;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "cuit")
    private String cuit;

    @Column(name = "condicion_iva")
    private String condicionIva;

    @Column(name = "importe")
    private BigDecimal importe;

    @Column(name = "cae")
    private String cae;

    @Column(name = "fecha_recibo")
    private OffsetDateTime fechaRecibo;

    @Column(name = "fecha_vencimiento_cae")
    private OffsetDateTime fechaVencimientoCae;
}
