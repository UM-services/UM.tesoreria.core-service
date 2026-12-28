package um.tesoreria.core.hexagonal.cobranza.debito.infrastructure.persistence.entity;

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

import java.time.OffsetDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "debito", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"facultad_id", "tipo_chequera_id", "chequera_serie_id", "producto_id",
                "alternativa_id", "cuota_id", "debito_tipo_id"})
})
public class DebitoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "debito_id")
    private Long debitoId;

    @Column(name = "facultad_id")
    private Integer facultadId;

    @Column(name = "tipo_chequera_id")
    private Integer tipoChequeraId;

    @Column(name = "chequera_serie_id")
    private Long chequeraSerieId;

    @Column(name = "chequera_id")
    private Long chequeraId;

    @Column(name = "producto_id")
    private Integer productoId;

    @Column(name = "alternativa_id")
    private Integer alternativaId;

    @Column(name = "cuota_id")
    private Integer cuotaId;

    @Column(name = "fecha_vencimiento")
    private OffsetDateTime fechaVencimiento;

    @Column(name = "fecha_baja")
    private OffsetDateTime fechaBaja;

    @Column(name = "debito_tipo_id")
    private Integer debitoTipoId;

    @Column(name = "cbu")
    private String cbu;

    @Column(name = "numero_tarjeta")
    private String numeroTarjeta;

    @Builder.Default
    @Column(name = "observaciones")
    private String observaciones = "";

    @Column(name = "fecha_envio")
    private OffsetDateTime fechaEnvio;

    @Builder.Default
    @Column(name = "rechazado")
    private Byte rechazado = 0;

    @Builder.Default
    @Column(name = "motivo_rechazo")
    private String motivoRechazo = "";

    @Column(name = "archivo_banco_id")
    private Long archivoBancoId;
}
