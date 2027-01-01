package um.tesoreria.core.hexagonal.chequera.tipoChequeraMercadoPagoCreditCard.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import um.tesoreria.core.model.Auditable;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tipo_chequera_mercado_pago_credit_card", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"tipo_chequera_id", "alternativa_id"})
})
public class TipoChequeraMercadoPagoCreditCardEntity extends Auditable {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "tipo_chequera_id")
    private Integer tipoChequeraId;

    @Column(name = "alternativa_id")
    private Integer alternativaId;

    @Column(name = "installments")
    private Integer installments;

    @Column(name = "default_installments")
    private Integer defaultInstallments;

    @Builder.Default
    @Column(name = "active")
    private Byte active = 1;
}
