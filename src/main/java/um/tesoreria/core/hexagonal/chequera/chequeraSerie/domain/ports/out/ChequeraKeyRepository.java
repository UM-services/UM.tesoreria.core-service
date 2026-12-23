package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraKey;

import java.util.List;

public interface ChequeraKeyRepository {
    List<ChequeraKey> findAllByChequeraKeyInOrderByLectivoIdDesc(List<String> chequeraKeys);
}
