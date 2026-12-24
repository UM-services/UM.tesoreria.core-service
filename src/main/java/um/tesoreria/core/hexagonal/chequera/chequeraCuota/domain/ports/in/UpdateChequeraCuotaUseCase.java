package um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuota;

import java.time.OffsetDateTime;

public interface UpdateChequeraCuotaUseCase {
    ChequeraCuota update(ChequeraCuota newChequeraCuota, Long chequeraCuotaId);

    void updateVencimientos(Long chequeraCuotaId, OffsetDateTime vencimiento1, OffsetDateTime vencimiento2,
                            OffsetDateTime vencimiento3);
}
