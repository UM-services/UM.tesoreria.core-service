package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model;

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
public class DatosFiscalesFacturacion {

    private String cuit;
    private String razonSocial;
    private String domicilio;
    private String email;
    private String condicionIva;
}
