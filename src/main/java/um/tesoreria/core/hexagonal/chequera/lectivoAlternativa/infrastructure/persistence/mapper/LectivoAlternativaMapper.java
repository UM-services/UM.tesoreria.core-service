package um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.domain.model.LectivoAlternativa;
import um.tesoreria.core.hexagonal.chequera.lectivoAlternativa.infrastructure.persistence.entity.LectivoAlternativaEntity;

@Component
public class LectivoAlternativaMapper {

    public LectivoAlternativa toDomain(LectivoAlternativaEntity entity) {
        if (entity == null) return null;
        return LectivoAlternativa.builder()
                .lectivoAlternativaId(entity.getLectivoAlternativaId())
                .facultadId(entity.getFacultadId())
                .lectivoId(entity.getLectivoId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .titulo(entity.getTitulo())
                .cuotas(entity.getCuotas())
                .descuentoPagoTermino(entity.getDescuentoPagoTermino())
                .build();
    }

    public LectivoAlternativaEntity toEntity(LectivoAlternativa domain) {
        if (domain == null) return null;
        LectivoAlternativaEntity entity = new LectivoAlternativaEntity();
        entity.setLectivoAlternativaId(domain.getLectivoAlternativaId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setLectivoId(domain.getLectivoId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setProductoId(domain.getProductoId());
        entity.setAlternativaId(domain.getAlternativaId());
        entity.setTitulo(domain.getTitulo());
        entity.setCuotas(domain.getCuotas());
        entity.setDescuentoPagoTermino(domain.getDescuentoPagoTermino());
        return entity;
    }
}
