package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.web.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class BackfillRequest {

    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
    private Integer limite;
}
