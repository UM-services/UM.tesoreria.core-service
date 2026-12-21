package um.tesoreria.core.hexagonal.chequera.baja.domain.ports.out;

import java.util.List;

public interface AnulacionBajaGateway {

    record CuotaBaja(Long chequeraCuotaId, Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                     Integer productoId, Integer alternativaId, Integer cuotaId) {
    }

    List<CuotaBaja> findCuotas(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);

    void marcarCuotaActiva(Long chequeraCuotaId);

    void recalcularTotal(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                         Integer productoId, Integer alternativaId);

}
