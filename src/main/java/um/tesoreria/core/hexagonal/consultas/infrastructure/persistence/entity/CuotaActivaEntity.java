package um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "`vw_cuotasActivas`")
@IdClass(value = CuotaActivaPk.class)
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuotaActivaEntity implements Serializable {

    private static final long serialVersionUID = 7348921360472518412L;

    @Id
    @Column(name = "facultad_id")
    private Integer facultadId;

    @Id
    @Column(name = "tipochequera_id")
    private Integer tipoChequeraId;

    @Id
    @Column(name = "chequeraserie_id")
    private Long chequeraSerieId;

    @Id
    @Column(name = "producto_id")
    private Integer productoId;

    @Id
    @Column(name = "alternativa_id")
    private Integer alternativaId;

    @Id
    @Column(name = "cuota_id")
    private Integer cuotaId;

    @Column(name = "mes")
    private Integer mes;

    @Column(name = "anho")
    private Integer anho;

    @Column(name = "vencimiento1")
    private OffsetDateTime vencimiento1;

    @Column(name = "importe1")
    private BigDecimal importe1;

    @Column(name = "persona_id")
    private BigDecimal personaId;

    @Column(name = "documento_id")
    private Integer documentoId;

    @Column(name = "lectivo_id")
    private Integer lectivoId;

    @Column(name = "aranceltipo_id")
    private Integer arancelTipoId;

    @Column(name = "geografica_id")
    private Integer geograficaId;

    @Column(name = "fecha_pago")
    private OffsetDateTime fechaPago;

    @Column(name = "importe_pago")
    private BigDecimal importePago;

    @Column(name = "tipopago_id")
    private Integer tipoPagoId;

}
