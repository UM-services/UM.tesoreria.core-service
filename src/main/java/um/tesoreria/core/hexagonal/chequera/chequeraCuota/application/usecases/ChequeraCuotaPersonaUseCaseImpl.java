package um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.in.ChequeraCuotaPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaPersonaRepository;

import java.math.BigDecimal;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraCuotaPersonaUseCaseImpl implements ChequeraCuotaPersonaUseCase {
    private final ChequeraCuotaPersonaRepository repository;

    @Override
    public Optional<ChequeraCuotaPersona> findByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(
            BigDecimal personaId, Integer documentoId, Integer facultadId, Integer anho, Integer mes) {
        return repository.findTopByPersonaIdAndDocumentoIdAndFacultadIdAndAnhoAndMes(personaId,
                documentoId, facultadId, anho, mes);
    }
}
