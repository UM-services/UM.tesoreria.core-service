package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;

import java.util.List;

public interface GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCase {

    List<TipoChequeraFacultadLectivoGeograficaCantidad> findAllBySede(Integer facultadId, Integer lectivoId,
                                                                      Integer geograficaId);

}
