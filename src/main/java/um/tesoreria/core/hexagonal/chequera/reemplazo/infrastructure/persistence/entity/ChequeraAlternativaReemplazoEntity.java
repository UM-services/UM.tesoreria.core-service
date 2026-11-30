package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Copia de {@code chequera_alternativa} en las tablas de reemplazo.
 * Se usa para mover una chequera completa a {@code chequera_alternativa_reemplazo}
 * y poder restaurarla al deshacer el reemplazo.
 */
@Data
@Entity
@Table(name = "chequera_alternativa_reemplazo", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "car_fac_id", "car_tch_id", "car_chs_id", "car_pro_id", "car_alt_id" })
})
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChequeraAlternativaReemplazoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CAR_ID")
    private Long id;

    @Column(name = "CAR_Fac_ID")
    private Integer facultadId;

    @Column(name = "CAR_TCh_ID")
    private Integer tipoChequeraId;

    @Column(name = "CAR_ChS_ID")
    private Long chequeraSerieId;

    @Column(name = "CAR_Pro_ID")
    private Integer productoId;

    @Column(name = "CAR_Alt_ID")
    private Integer alternativaId;

    @Builder.Default
    @Column(name = "CAR_Titulo")
    private String titulo = "";

    @Builder.Default
    @Column(name = "CAR_Cuotas")
    private Integer cuotas = 0;

}
