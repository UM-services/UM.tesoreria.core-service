package um.tesoreria.core.hexagonal.cobranza.debito.domain.ports.in;

import um.tesoreria.core.hexagonal.cobranza.debito.domain.model.Debito;

import java.time.OffsetDateTime;
import java.util.List;

public interface ProcesoBajaDebitoUseCase {
    List<Debito> findAllAsociados(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId,
                                  Integer productoId, Integer alternativaId, Integer cuotaId);
    void updateFechaBaja(Long debitoId, OffsetDateTime fechaBaja);
}
