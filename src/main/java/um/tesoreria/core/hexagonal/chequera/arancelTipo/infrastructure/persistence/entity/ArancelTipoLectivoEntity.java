package um.tesoreria.core.hexagonal.chequera.arancelTipo.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;
import um.tesoreria.core.model.Auditable;

import java.io.Serializable;

@Getter
@Setter
@Entity
@Table(name = "vw_aranceltipo_lectivo")
@Immutable
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArancelTipoLectivoEntity extends Auditable implements Serializable {

    private static final long serialVersionUID = 1449001314127459147L;

    @Id
    @Column(name = "unified")
    private String unified;

    @Column(name = "art_id")
    private Integer arancelTipoId;

    @Column(name = "art_descripcion")
    private String descripcion;

    @Column(name = "lectivo_id")
    private Integer lectivoId;

}
