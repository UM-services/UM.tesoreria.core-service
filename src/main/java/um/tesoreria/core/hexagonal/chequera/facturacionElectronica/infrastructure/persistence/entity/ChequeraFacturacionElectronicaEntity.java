package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import um.tesoreria.core.model.Auditable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "chequera_facturacion_electronica")
public class ChequeraFacturacionElectronicaEntity extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long chequeraFacturacionElectronicaId;
    private Long chequeraId;
    @Builder.Default
    private String cuit = "";
    @Builder.Default
    private String razonSocial = "";
    @Builder.Default
    private String domicilio = "";
    @Builder.Default
    private String email = "";
    @Builder.Default
    private String condicionIva = "";

}
