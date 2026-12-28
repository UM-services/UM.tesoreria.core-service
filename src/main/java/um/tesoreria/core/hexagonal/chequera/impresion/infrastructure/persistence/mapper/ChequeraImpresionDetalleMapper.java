package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.entity.ChequeraImpresionDetalleEntity;

@Component
public class ChequeraImpresionDetalleMapper {

    public ChequeraImpresionDetalle toDomain(ChequeraImpresionDetalleEntity entity) {
        if (entity == null) return null;
        return ChequeraImpresionDetalle.builder()
                .chequeraImpresionDetalleId(entity.getChequeraImpresionDetalleId())
                .chequeraImpresionCabeceraId(entity.getChequeraImpresionCabeceraId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .cuotaId(entity.getCuotaId())
                .titulo(entity.getTitulo())
                .total(entity.getTotal())
                .cuotas(entity.getCuotas())
                .mes(entity.getMes())
                .anho(entity.getAnho())
                .arancelTipoId(entity.getArancelTipoId())
                .vencimiento1(entity.getVencimiento1())
                .importe1(entity.getImporte1())
                .vencimiento2(entity.getVencimiento2())
                .importe2(entity.getImporte2())
                .vencimiento3(entity.getVencimiento3())
                .importe3(entity.getImporte3())
                .usuarioId(entity.getUsuarioId())
                .version(entity.getVersion())
                .build();
    }

    public ChequeraImpresionDetalleEntity toEntity(ChequeraImpresionDetalle domain) {
        if (domain == null) return null;
        ChequeraImpresionDetalleEntity entity = new ChequeraImpresionDetalleEntity();
        entity.setChequeraImpresionDetalleId(domain.getChequeraImpresionDetalleId());
        entity.setChequeraImpresionCabeceraId(domain.getChequeraImpresionCabeceraId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        entity.setChequeraSerieId(domain.getChequeraSerieId());
        entity.setProductoId(domain.getProductoId());
        entity.setAlternativaId(domain.getAlternativaId());
        entity.setCuotaId(domain.getCuotaId());
        entity.setTitulo(domain.getTitulo());
        entity.setTotal(domain.getTotal());
        entity.setCuotas(domain.getCuotas());
        entity.setMes(domain.getMes());
        entity.setAnho(domain.getAnho());
        entity.setArancelTipoId(domain.getArancelTipoId());
        entity.setVencimiento1(domain.getVencimiento1());
        entity.setImporte1(domain.getImporte1());
        entity.setVencimiento2(domain.getVencimiento2());
        entity.setImporte2(domain.getImporte2());
        entity.setVencimiento3(domain.getVencimiento3());
        entity.setImporte3(domain.getImporte3());
        entity.setUsuarioId(domain.getUsuarioId());
        entity.setVersion(domain.getVersion());
        return entity;
    }
}
