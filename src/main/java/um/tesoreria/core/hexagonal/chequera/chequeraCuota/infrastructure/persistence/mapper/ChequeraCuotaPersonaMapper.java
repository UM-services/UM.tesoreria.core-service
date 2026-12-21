package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaPersonaEntity;

@Component
public class ChequeraCuotaPersonaMapper {
    public ChequeraCuotaPersona toDomain(ChequeraCuotaPersonaEntity e) {
        if (e == null) return null;
        return ChequeraCuotaPersona.builder().chequeraCuotaId(e.getChequeraCuotaId())
                .personaId(e.getPersonaId()).documentoId(e.getDocumentoId())
                .facultadId(e.getFacultadId()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).productoId(e.getProductoId())
                .alternativaId(e.getAlternativaId()).cuotaId(e.getCuotaId()).mes(e.getMes())
                .anho(e.getAnho()).vencimiento1(e.getVencimiento1()).importe1(e.getImporte1())
                .importe1Original(e.getImporte1Original()).vencimiento2(e.getVencimiento2())
                .importe2(e.getImporte2()).importe2Original(e.getImporte2Original())
                .vencimiento3(e.getVencimiento3()).importe3(e.getImporte3())
                .importe3Original(e.getImporte3Original()).codigoBarras(e.getCodigoBarras())
                .i2Of5(e.getI2Of5()).pagado(e.getPagado()).baja(e.getBaja()).manual(e.getManual())
                .tramoId(e.getTramoId()).created(e.getCreated()).updated(e.getUpdated()).build();
    }
}
