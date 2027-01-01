package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.domain.model.ChequeraPagoAsiento;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoAsientoEntity;

@Component
public class ChequeraPagoAsientoMapper {

    public ChequeraPagoAsiento toDomain(ChequeraPagoAsientoEntity entity) {
        if (entity == null) return null;
        return ChequeraPagoAsiento.builder()
                .chequeraPagoAsientoId(entity.getChequeraPagoAsientoId())
                .chequeraPagoId(entity.getChequeraPagoId())
                .chequeraPagoReemplazoId(entity.getChequeraPagoReemplazoId())
                .tipoPagoId(entity.getTipoPagoId())
                .fecha(entity.getFecha())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .cuotaId(entity.getCuotaId())
                .orden(entity.getOrden())
                .item(entity.getItem())
                .cuenta(entity.getCuenta())
                .debita(entity.getDebita())
                .importe(entity.getImporte())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }

    public ChequeraPagoAsientoEntity toEntity(ChequeraPagoAsiento domain) {
        if (domain == null) return null;
        ChequeraPagoAsientoEntity entity = new ChequeraPagoAsientoEntity();
        entity.setChequeraPagoAsientoId(domain.getChequeraPagoAsientoId());
        entity.setChequeraPagoId(domain.getChequeraPagoId());
        entity.setChequeraPagoReemplazoId(domain.getChequeraPagoReemplazoId());
        entity.setTipoPagoId(domain.getTipoPagoId());
        entity.setFecha(domain.getFecha());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setChequeraSerieId(domain.getChequeraSerieId());
        entity.setProductoId(domain.getProductoId());
        entity.setAlternativaId(domain.getAlternativaId());
        entity.setCuotaId(domain.getCuotaId());
        entity.setOrden(domain.getOrden());
        entity.setItem(domain.getItem());
        entity.setCuenta(domain.getCuenta());
        entity.setDebita(domain.getDebita());
        entity.setImporte(domain.getImporte());
        entity.setCreated(domain.getCreated());
        entity.setUpdated(domain.getUpdated());
        return entity;
    }

}
