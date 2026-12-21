package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Getter @Setter @Entity
@Table(name = "chequera_serie_reemplazo", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"CSR_Fac_ID", "CSR_TCh_ID", "CSR_ChS_ID"})})
@EqualsAndHashCode(callSuper = false)
@Builder @NoArgsConstructor @AllArgsConstructor
public class ChequeraSerieReemplazoEntity extends Auditable {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "clave")
    private Long chequeraReemplazoId;
    @Column(name = "CSR_Fac_ID") private Integer facultadId;
    @Column(name = "CSR_TCh_ID") private Integer tipoChequeraId;
    @Column(name = "CSR_ChS_ID") private Long chequeraSerieId;
    @Column(name = "CSR_Per_ID") private BigDecimal personaId;
    @Column(name = "CSR_Doc_ID") private Integer documentoId;
    @Column(name = "CSR_Lec_ID") private Integer lectivoId;
    @Column(name = "CSR_ArT_ID") private Long arancelTipoId;
    @Column(name = "CSR_Cur_ID") private Integer cursoId;
    @Builder.Default @Column(name = "CSR_Asentado") private int asentado = 0;
    @Builder.Default @Column(name = "CSR_Geo_ID") private Integer geograficaId = 1;
    @Builder.Default @Column(name = "CSR_Fecha") private OffsetDateTime fecha = OffsetDateTime.now();
    @Builder.Default @Column(name = "CSR_CuotasP") private int cuotasPagadas = 0;
    @Builder.Default @Column(name = "CSR_Observ") private String observaciones = "";
    @Builder.Default @Column(name = "CSR_Alt_ID") private Integer alternativaId = 1;
    @Builder.Default @Column(name = "csr_algopagado") private byte algoPagado = 0;
    @Column(name = "CSR_TIm_ID") private Integer tipoImpresionId;
    private String usuarioId;
}
