package um.tesoreria.core.hexagonal.contable.cuenta.domain.ports.out;

import um.tesoreria.core.hexagonal.contable.cuenta.domain.model.CuentaSearch;

import java.util.List;

public interface CuentaSearchRepository {
    List<CuentaSearch> findAllByStrings(List<String> conditions, Boolean visible);
}
