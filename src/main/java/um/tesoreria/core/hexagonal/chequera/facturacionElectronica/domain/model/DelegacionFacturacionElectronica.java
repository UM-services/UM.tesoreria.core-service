package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DelegacionFacturacionElectronica {

    private Long chequeraFacturacionElectronicaId;
    private Long chequeraId;
    private String cuit;
    private String razonSocial;
    private String domicilio;
    private String email;
    private String condicionIva;
}
