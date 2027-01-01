package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

@Getter
@Setter
@Entity
@Table(name = "vw_tipochequera_lectivo_sede")
@Immutable
@IdClass(TipoChequeraLectivoSedeEntityId.class)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoChequeraLectivoSedeEntity {
    @Id
    @Column(name = "tch_id")
    private Integer tipoChequeraId;
    @Id
    private Integer facultadId;
    @Id
    private Integer lectivoId;
    @Id
    @Column(name = "tch_geo_id")
    private Integer geograficaId;
    @Column(name = "tch_nombre")
    private String nombre;
    @Column(name = "tch_prefijo")
    private String prefijo;
    @Column(name = "tch_cch_id")
    private Integer claseChequeraId;
    @Column(name = "tch_imprimir")
    private Byte imprimir;
    @Column(name = "tch_contado")
    private Byte contado;
    private String sede;
}
