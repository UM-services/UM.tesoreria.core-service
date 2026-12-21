package um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.domain.model.CarreraChequera;
import um.tesoreria.core.hexagonal.chequera.carreraChequera.infrastructure.persistence.entity.CarreraChequeraEntity;

@Component
public class CarreraChequeraMapper {

    public CarreraChequera toDomain(CarreraChequeraEntity entity) {
        if (entity == null) return null;
        return CarreraChequera.builder()
                .carreraChequeraId(entity.getCarreraChequeraId())
                .facultadId(entity.getFacultadId())
                .lectivoId(entity.getLectivoId())
                .planId(entity.getPlanId())
                .carreraId(entity.getCarreraId())
                .claseChequeraId(entity.getClaseChequeraId())
                .curso(entity.getCurso())
                .geograficaId(entity.getGeograficaId())
                .tipoChequeraId(entity.getTipoChequeraId())
                .build();
    }

    public CarreraChequeraEntity toEntity(CarreraChequera domain) {
        if (domain == null) return null;
        CarreraChequeraEntity entity = new CarreraChequeraEntity();
        entity.setCarreraChequeraId(domain.getCarreraChequeraId());
        entity.setFacultadId(domain.getFacultadId());
        entity.setLectivoId(domain.getLectivoId());
        entity.setPlanId(domain.getPlanId());
        entity.setCarreraId(domain.getCarreraId());
        entity.setClaseChequeraId(domain.getClaseChequeraId());
        entity.setCurso(domain.getCurso());
        entity.setGeograficaId(domain.getGeograficaId());
        entity.setTipoChequeraId(domain.getTipoChequeraId());
        return entity;
    }
}
