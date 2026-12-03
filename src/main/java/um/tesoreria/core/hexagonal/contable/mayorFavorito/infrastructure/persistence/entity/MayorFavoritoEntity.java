package um.tesoreria.core.hexagonal.contable.mayorFavorito.infrastructure.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.DynamicUpdate;
import um.tesoreria.core.model.Auditable;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@DynamicUpdate
@Table(name = "mayor_favorito")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MayorFavoritoEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "favorito_id")
    private Long favoritoId;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "nombre", length = 80, nullable = false)
    private String nombre;

    /** Cuentas en el orden elegido: la posición se guarda en {@code orden}. */
    @Builder.Default
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "mayor_favorito_cuenta", joinColumns = @JoinColumn(name = "favorito_id"))
    @OrderColumn(name = "orden")
    @Column(name = "numero_cuenta", nullable = false)
    private List<Long> cuentas = new ArrayList<>();
}