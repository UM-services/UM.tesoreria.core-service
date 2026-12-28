package um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.repository;

import um.tesoreria.core.hexagonal.contable.cuenta.infrastructure.persistence.entity.CuentaSearchEntity;

import java.util.List;

public interface JpaCuentaSearchRepositoryCustom {
    List<CuentaSearchEntity> findAllByStrings(List<String> conditions, Boolean visible);
}
