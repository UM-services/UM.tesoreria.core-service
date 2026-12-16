package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto;

import lombok.Getter;
import lombok.Setter;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion;

@Getter
@Setter
public class TrabajosRequest {

    private EstadoTrabajoFacturacion estado;
    private Integer page;
    private Integer size;
}
