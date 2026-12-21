package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.web.dto.LectivoAlternativaResponse;

@Component
public class LectivoAlternativaDtoMapper {

    public LectivoAlternativaResponse toResponse(LectivoAlternativa domain) {
        if (domain == null) return null;
        return LectivoAlternativaResponse.builder()
                .lectivoAlternativaId(domain.getLectivoAlternativaId())
                .facultadId(domain.getFacultadId())
                .lectivoId(domain.getLectivoId())
                .tipoChequeraId(domain.getTipoChequeraId())
                .productoId(domain.getProductoId())
                .alternativaId(domain.getAlternativaId())
                .titulo(domain.getTitulo())
                .cuotas(domain.getCuotas())
                .descuentoPagoTermino(domain.getDescuentoPagoTermino())
                .build();
    }
}
