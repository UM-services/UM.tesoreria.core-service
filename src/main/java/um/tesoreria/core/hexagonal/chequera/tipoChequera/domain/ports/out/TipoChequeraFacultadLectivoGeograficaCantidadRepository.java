package um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out;

import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;

import java.util.List;

public interface TipoChequeraFacultadLectivoGeograficaCantidadRepository {

    List<TipoChequeraFacultadLectivoGeograficaCantidad> findAllByFacultadIdAndLectivoIdAndGeograficaId(
            int facultadId, int lectivoId, int geograficaId);

}
