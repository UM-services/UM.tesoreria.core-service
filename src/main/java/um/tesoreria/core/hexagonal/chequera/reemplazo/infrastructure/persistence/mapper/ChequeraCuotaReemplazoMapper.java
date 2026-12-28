package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraCuotaReemplazoEntity;

@Component
public class ChequeraCuotaReemplazoMapper {
    public ChequeraCuotaReemplazo toDomain(ChequeraCuotaReemplazoEntity e) {
        if (e == null) return null;
        return ChequeraCuotaReemplazo.builder()
                .chequeraCuotaReemplazoId(e.getChequeraCuotaReemplazoId()).facultadId(e.getFacultadId())
                .tipoChequeraId(e.getTipoChequeraId()).chequeraSerieId(e.getChequeraSerieId())
                .productoId(e.getProductoId()).alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId())
                .mes(e.getMes()).anho(e.getAnho()).arancelTipoId(e.getArancelTipoId())
                .vencimiento1(e.getVencimiento1()).importe1(e.getImporte1()).importe1Original(e.getImporte1Original())
                .vencimiento2(e.getVencimiento2()).importe2(e.getImporte2()).importe2Original(e.getImporte2Original())
                .vencimiento3(e.getVencimiento3()).importe3(e.getImporte3()).importe3Original(e.getImporte3Original())
                .codigoBarras(e.getCodigoBarras()).i2Of5(e.getI2Of5()).pagado(e.getPagado()).baja(e.getBaja())
                .manual(e.getManual()).tramoId(e.getTramoId()).compensada(e.getCompensada()).build();
    }
    public ChequeraCuotaReemplazoEntity toEntity(ChequeraCuotaReemplazo d) {
        if (d == null) return null;
        return ChequeraCuotaReemplazoEntity.builder()
                .chequeraCuotaReemplazoId(d.getChequeraCuotaReemplazoId()).facultadId(d.getFacultadId())
                .tipoChequeraId(d.getTipoChequeraId()).chequeraSerieId(d.getChequeraSerieId())
                .productoId(d.getProductoId()).alternativaId(d.getAlternativaId()).cuotaId(d.getCuotaId())
                .mes(d.getMes()).anho(d.getAnho()).arancelTipoId(d.getArancelTipoId())
                .vencimiento1(d.getVencimiento1()).importe1(d.getImporte1()).importe1Original(d.getImporte1Original())
                .vencimiento2(d.getVencimiento2()).importe2(d.getImporte2()).importe2Original(d.getImporte2Original())
                .vencimiento3(d.getVencimiento3()).importe3(d.getImporte3()).importe3Original(d.getImporte3Original())
                .codigoBarras(d.getCodigoBarras()).i2Of5(d.getI2Of5()).pagado(d.getPagado()).baja(d.getBaja())
                .manual(d.getManual()).tramoId(d.getTramoId()).compensada(d.getCompensada()).build();
    }
}
