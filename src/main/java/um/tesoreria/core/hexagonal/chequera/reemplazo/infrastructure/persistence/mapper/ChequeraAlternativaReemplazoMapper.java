package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraAlternativaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraAlternativaReemplazoEntity;

@Component
public class ChequeraAlternativaReemplazoMapper {
    public ChequeraAlternativaReemplazo toDomain(ChequeraAlternativaReemplazoEntity e) {
        if (e == null) return null;
        return ChequeraAlternativaReemplazo.builder().chequeraAlternativaReemplazoId(e.getId())
                .facultadId(e.getFacultadId()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).productoId(e.getProductoId())
                .alternativaId(e.getAlternativaId()).titulo(e.getTitulo()).cuotas(e.getCuotas()).build();
    }
    public ChequeraAlternativaReemplazoEntity toEntity(ChequeraAlternativaReemplazo d) {
        if (d == null) return null;
        return ChequeraAlternativaReemplazoEntity.builder().id(d.getChequeraAlternativaReemplazoId())
                .facultadId(d.getFacultadId()).tipoChequeraId(d.getTipoChequeraId())
                .chequeraSerieId(d.getChequeraSerieId()).productoId(d.getProductoId())
                .alternativaId(d.getAlternativaId()).titulo(d.getTitulo()).cuotas(d.getCuotas()).build();
    }
}
