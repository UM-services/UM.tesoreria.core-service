package um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaActiva;
import um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.entity.CuotaActivaEntity;

@Component
public class CuotaActivaMapper {

    public CuotaActiva toDomainModel(CuotaActivaEntity entity) {
        if (entity == null) return null;
        return CuotaActiva.builder()
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .productoId(entity.getProductoId())
                .alternativaId(entity.getAlternativaId())
                .cuotaId(entity.getCuotaId())
                .mes(entity.getMes())
                .anho(entity.getAnho())
                .vencimiento1(entity.getVencimiento1())
                .importe1(entity.getImporte1())
                .personaId(entity.getPersonaId())
                .documentoId(entity.getDocumentoId())
                .lectivoId(entity.getLectivoId())
                .arancelTipoId(entity.getArancelTipoId())
                .geograficaId(entity.getGeograficaId())
                .fechaPago(entity.getFechaPago())
                .importePago(entity.getImportePago())
                .tipoPagoId(entity.getTipoPagoId())
                .build();
    }

}
