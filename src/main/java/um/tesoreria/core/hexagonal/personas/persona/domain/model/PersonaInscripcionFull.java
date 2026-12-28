package um.tesoreria.core.hexagonal.personas.persona.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonaInscripcionFull {

    private PersonaInscripcionFacultad inscripcion;
    private PersonaInscripcionPago inscripcionPago;
    private PersonaDatosPago personaPago;
    private PersonaDomicilioPago domicilioPago;

}
