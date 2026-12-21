package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.infrastructure.persistence.entity.ChequeraAlternativaEntity;

@Component
public class ChequeraAlternativaMapper {

    public ChequeraAlternativa toDomain(ChequeraAlternativaEntity entity) {
        if (entity == null) return null;
        return ChequeraAlternativa.builder()
                .chequeraAlternativaId(entity.getChequeraAlternativaId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .titulo(entity.getTitulo())
                .cuotas(entity.getCuotas())
                .build();
    }

    public ChequeraAlternativaEntity toEntity(ChequeraAlternativa domain) {
        if (domain == null) return null;
        ChequeraAlternativaEntity entity = new ChequeraAlternativaEntity();
        entity.setChequeraAlternativaId(domain.getChequeraAlternativaId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setChequeraSerieId(domain.getChequeraSerieId());
        entity.setProductoId(domain.getProductoId());
        entity.setAlternativaId(domain.getAlternativaId());
        entity.setTitulo(domain.getTitulo());
        entity.setCuotas(domain.getCuotas());
        return entity;
    }
}
