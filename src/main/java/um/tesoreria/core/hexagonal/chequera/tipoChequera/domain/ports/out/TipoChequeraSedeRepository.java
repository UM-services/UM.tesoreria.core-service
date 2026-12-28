package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSede;

import java.util.List;
import java.util.Optional;

public interface TipoChequeraSedeRepository {
    List<TipoChequeraSede> findAll();
    List<TipoChequeraSede> findAllByGeograficaId(Integer geograficaId);
    List<TipoChequeraSede> findAllByIds(List<Integer> tipoChequeraIds);
    List<TipoChequeraSede> findAllByTipoChequeraIdInAndClaseChequeraIdIn(List<Integer> tipoChequeraIds,
                                                                        List<Integer> claseChequeraIds);
    Optional<TipoChequeraSede> findByTipoChequeraId(Integer tipoChequeraId);
}
