package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RangoRecibosRequest {

    private LocalDate fechaDesde;
    private LocalDate fechaHasta;
}
