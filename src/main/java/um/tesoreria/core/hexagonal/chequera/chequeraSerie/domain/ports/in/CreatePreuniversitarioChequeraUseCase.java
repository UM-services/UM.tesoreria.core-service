package um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in;

import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.PreuniversitarioChequeraData;

import java.math.BigDecimal;

public interface CreatePreuniversitarioChequeraUseCase {
    ChequeraSerie create(PreuniversitarioChequeraData data);

    default ChequeraSerie create(Request request) {
        return create(new PreuniversitarioChequeraData(request.propuesta(), request.responsableAcademica(),
                request.ubicacion(), request.personaId(), request.documentoId()));
    }

    record Request(Integer propuesta, Integer responsableAcademica, Integer ubicacion, BigDecimal personaId,
                   Integer documentoId) {
    }
}
