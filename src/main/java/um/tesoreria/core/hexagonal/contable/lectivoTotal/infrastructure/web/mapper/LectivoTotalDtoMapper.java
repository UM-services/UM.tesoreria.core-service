package um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.domain.model.LectivoTotal;
import um.tesoreria.core.hexagonal.contable.lectivoTotal.infrastructure.web.dto.LectivoTotalResponse;

@Component
public class LectivoTotalDtoMapper {

    public LectivoTotalResponse toResponse(LectivoTotal domain) {
        return new LectivoTotalResponse(domain.getLectivoTotalId(), domain.getFacultadId(), domain.getLectivoId(),
                domain.getTipoChequeraId(), domain.getProductoId(), domain.getTotal(), domain.getCreated(),
                domain.getUpdated());
    }

}
