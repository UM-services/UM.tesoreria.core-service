package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaginaTrabajosFacturacion {

    private List<TrabajoFacturacion> trabajos;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}
