package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.persistence.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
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
@Entity
@Table(name = "contratofactura", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"cfa_con_clave", "cfa_tco_id", "cfa_prefijo", "cfa_nrocomprob"})})
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContratoFacturaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cfa_id")
    private Long contratofacturaId;

    @Column(name = "cfa_con_clave")
    private Long contratoId;

    @Column(name = "cfa_tco_id")
    private Integer comprobanteId;

    @Builder.Default
    @Column(name = "cfa_prefijo")
    private Integer prefijo = 0;

    @Column(name = "cfa_nrocomprob")
    private Long numerocomprobante;

    @Column(name = "cfa_fecha")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime fecha;

    @Builder.Default
    @Column(name = "cfa_importe")
    private BigDecimal importe = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "cfa_pendiente")
    private Byte pendiente = 0;

    @Builder.Default
    @Column(name = "cfa_excluido")
    private Byte excluido = 0;

    @Column(name = "cfa_acreditacion")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ssXX", timezone = "UTC")
    private OffsetDateTime acreditacion;

    @Builder.Default
    @Column(name = "cfa_envio")
    private Integer envio = 0;

    @Builder.Default
    @Column(name = "cfa_cbu")
    private String cbu = "";
}
