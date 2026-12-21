package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

@Data
@Entity
@Table(name = "chequera_serie_control", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"csc_fac_id", "csc_tch_id", "csc_chs_id"})})
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ChequeraSerieControlEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "csc_id")
    private Long chequeraSerieControlId;

    @Column(name = "csc_fac_id")
    private Integer facultadId;

    @Column(name = "csc_tch_id")
    private Integer tipoChequeraId;

    @Column(name = "csc_chs_id")
    private Long chequeraSerieId;

    @Column(name = "csc_reemplazada")
    private Byte reemplazada = 0;

    @Column(name = "csc_fac_id_nueva")
    private Integer facultadIdNueva;

    @Column(name = "csc_tch_id_nueva")
    private Integer tipoChequeraIdNueva;

    @Column(name = "csc_chs_id_nueva")
    private Long chequeraSerieIdNueva;

    private Byte eliminada = 0;

}
