package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.SpoterData;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.SpoterDataEntity;

@Component
public class SpoterDataMapper {
    public SpoterData toDomain(SpoterDataEntity e) {
        if (e == null) return null;
        return SpoterData.builder()
                .spoterDataId(e.getSpoterDataId()).personaId(e.getPersonaId()).documentoId(e.getDocumentoId())
                .apellido(e.getApellido()).nombre(e.getNombre()).facultadId(e.getFacultadId())
                .geograficaId(e.getGeograficaId()).lectivoId(e.getLectivoId()).planId(e.getPlanId())
                .carreraId(e.getCarreraId()).emailPersonal(e.getEmailPersonal()).celular(e.getCelular())
                .status(e.getStatus()).message(e.getMessage()).tipoChequeraId(e.getTipoChequeraId())
                .chequeraSerieId(e.getChequeraSerieId()).alternativaId(e.getAlternativaId()).build();
    }

    public SpoterDataEntity toEntity(SpoterData d) {
        if (d == null) return null;
        return SpoterDataEntity.builder()
                .spoterDataId(d.getSpoterDataId()).personaId(d.getPersonaId()).documentoId(d.getDocumentoId())
                .apellido(d.getApellido()).nombre(d.getNombre()).facultadId(d.getFacultadId())
                .geograficaId(d.getGeograficaId()).lectivoId(d.getLectivoId()).planId(d.getPlanId())
                .carreraId(d.getCarreraId()).emailPersonal(d.getEmailPersonal()).celular(d.getCelular())
                .status(d.getStatus()).message(d.getMessage()).tipoChequeraId(d.getTipoChequeraId())
                .chequeraSerieId(d.getChequeraSerieId()).alternativaId(d.getAlternativaId()).build();
    }
}
