package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraTotalReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraTotalReemplazoEntity;

@Component
public class ChequeraTotalReemplazoMapper {
    public ChequeraTotalReemplazo toDomain(ChequeraTotalReemplazoEntity e) {
        if (e == null) return null;
        return ChequeraTotalReemplazo.builder().chequeraTotalReemplazoId(e.getId())
                .facultadId(e.getFacultadId()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).productoId(e.getProductoId())
                .total(e.getTotal()).pagado(e.getPagado()).build();
    }
    public ChequeraTotalReemplazoEntity toEntity(ChequeraTotalReemplazo d) {
        if (d == null) return null;
        return ChequeraTotalReemplazoEntity.builder().id(d.getChequeraTotalReemplazoId())
                .facultadId(d.getFacultadId()).tipoChequeraId(d.getTipoChequeraId())
                .chequeraSerieId(d.getChequeraSerieId()).productoId(d.getProductoId())
                .total(d.getTotal()).pagado(d.getPagado()).build();
    }
}
