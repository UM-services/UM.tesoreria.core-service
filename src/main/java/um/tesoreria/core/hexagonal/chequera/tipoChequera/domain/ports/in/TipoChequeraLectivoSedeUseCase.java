package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;

import java.util.List;

public interface TipoChequeraLectivoSedeUseCase {
    List<TipoChequeraLectivoSede> findAllByDisenho(Integer facultadId, Integer lectivoId, Integer geograficaId);
}
