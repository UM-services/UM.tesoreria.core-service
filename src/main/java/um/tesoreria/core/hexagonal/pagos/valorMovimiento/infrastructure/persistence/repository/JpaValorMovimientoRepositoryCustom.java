package um.tesoreria.core.hexagonal.pagos.valorMovimiento.infrastructure.persistence.repository;

import java.util.List;

public interface JpaValorMovimientoRepositoryCustom {

    List<Long> findIds(List<Long> valorMovimientoIds, Long numero, String nombreTitular);

}
