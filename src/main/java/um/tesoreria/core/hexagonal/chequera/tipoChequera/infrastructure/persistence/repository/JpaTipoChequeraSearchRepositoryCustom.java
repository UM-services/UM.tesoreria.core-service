package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraSearchEntity;

import java.util.List;

public interface JpaTipoChequeraSearchRepositoryCustom {
    List<TipoChequeraSearchEntity> findAllByStrings(List<String> conditions);
    List<TipoChequeraSearchEntity> findAllByStringsAndGeograficaId(List<String> conditions, Integer geograficaId);
}
