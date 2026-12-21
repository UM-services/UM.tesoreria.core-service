package um.tesoreria.core.hexagonal.chequera.plantillaArancel.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.domain.model.PlantillaArancel;
import um.tesoreria.core.hexagonal.chequera.plantillaArancel.infrastructure.web.dto.PlantillaArancelResponse;

@Component
public class PlantillaArancelDtoMapper {
    public PlantillaArancelResponse toResponse(PlantillaArancel domain) {
        return new PlantillaArancelResponse(domain.getFacultadId(), domain.getLectivoId(),
                domain.getTipochequeraId(), domain.getAranceltipoId(), domain.getProductoId(),
                domain.getAlternativaId(), domain.getCuotaId(), domain.getMes(), domain.getAnho(),
                domain.getPorcentaje(), domain.getVencimiento1(), domain.getImporte1(),
                domain.getImporte1original(), domain.getVencimiento2(), domain.getImporte2(),
                domain.getImporte2original(), domain.getVencimiento3(), domain.getImporte3(),
                domain.getImporte3original());
    }
}
