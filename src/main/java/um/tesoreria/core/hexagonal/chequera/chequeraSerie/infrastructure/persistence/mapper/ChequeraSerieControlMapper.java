package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieControl;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieControlEntity;

@Component
public class ChequeraSerieControlMapper {

    public ChequeraSerieControl toDomain(ChequeraSerieControlEntity entity) {
        if (entity == null) {
            return null;
        }
        return ChequeraSerieControl.builder()
                .chequeraSerieControlId(entity.getChequeraSerieControlId())
                .facultadId(entity.getFacultadId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .chequeraSerieId(entity.getChequeraSerieId())
                .reemplazada(entity.getReemplazada())
                .facultadIdNueva(entity.getFacultadIdNueva())
                .tipoChequeraIdNueva(entity.getTipoChequeraIdNueva())
                .chequeraSerieIdNueva(entity.getChequeraSerieIdNueva())
                .eliminada(entity.getEliminada())
                .build();
    }

    public ChequeraSerieControlEntity toEntity(ChequeraSerieControl domain) {
        if (domain == null) {
            return null;
        }
        return new ChequeraSerieControlEntity(
                domain.getChequeraSerieControlId(),
                domain.getFacultadId(),
                domain.getTipoChequeraId(),
                domain.getChequeraSerieId(),
                domain.getReemplazada(),
                domain.getFacultadIdNueva(),
                domain.getTipoChequeraIdNueva(),
                domain.getChequeraSerieIdNueva(),
                domain.getEliminada());
    }

}
