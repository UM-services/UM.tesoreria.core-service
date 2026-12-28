package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @Entity
@Table(name = "chequera_total_reemplazo")
@Builder @NoArgsConstructor @AllArgsConstructor
public class ChequeraTotalReemplazoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "CTR_ID")
    private Long id;
    @Column(name = "CTR_Fac_ID") private Integer facultadId;
    @Column(name = "CTR_TCh_ID") private Integer tipoChequeraId;
    @Column(name = "CTR_ChS_ID") private Long chequeraSerieId;
    @Column(name = "CTR_Pro_ID") private Integer productoId;
    @Column(name = "CTR_Total") private BigDecimal total;
    @Column(name = "CTR_Pagado") private BigDecimal pagado;
}
