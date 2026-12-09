/**
 *
 */
package um.tesoreria.core.model.view;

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
import um.tesoreria.core.model.view.pk.CuotaActivaPk;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Vista legacy {@code vw_cuotasActivas}: una fila por cuota activa con su primer
 * pago (si existe). Es la fuente del "Consolidado de Emisión de Chequeras".
 *
 * @author daniel
 */
@Data
@Entity
@Table(name = "vw_cuotasActivas")
@IdClass(value = CuotaActivaPk.class)
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuotaActiva implements Serializable {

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

    private Integer mes;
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
