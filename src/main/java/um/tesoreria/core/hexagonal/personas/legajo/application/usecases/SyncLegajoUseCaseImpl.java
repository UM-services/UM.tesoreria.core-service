package um.tesoreria.core.hexagonal.personas.legajo.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.personas.legajo.domain.model.Legajo;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.SyncLegajoUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.out.LegajoRepository;
import um.tesoreria.core.util.Tool;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class SyncLegajoUseCaseImpl implements SyncLegajoUseCase {
    private final LegajoRepository repository;

    @Override
    public Optional<LegajoInfo> findInfo(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        return repository.findByFacultadIdAndPersonaIdAndDocumentoId(facultadId, personaId, documentoId)
                .map(l -> new LegajoInfo(l.getLegajoId(), l.getPlanId(), l.getCarreraId()));
    }

    @Override
    public void save(Long legajoId, BigDecimal personaId, Integer documentoId, Integer facultadId,
                     Long numeroLegajo, OffsetDateTime fecha, Integer lectivoId, Integer planId,
                     Integer carreraId, Integer geograficaId, String contrasenha, byte intercambio,
                     byte tieneCarrera) {
        repository.save(Legajo.builder().legajoId(legajoId).personaId(personaId).documentoId(documentoId)
                .facultadId(facultadId).numeroLegajo(numeroLegajo).fecha(fecha).lectivoId(lectivoId)
                .planId(planId).carreraId(carreraId).tieneCarrera(tieneCarrera).geograficaId(geograficaId)
                .contrasenha(contrasenha).intercambio(intercambio).build());
    }

    @Override
    public void ensureSpoterLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                   Integer lectivoId, Integer planId, Integer carreraId, Integer geograficaId) {
        if (repository.findByFacultadIdAndPersonaIdAndDocumentoId(facultadId, personaId, documentoId).isPresent()) {
            return;
        }
        repository.save(Legajo.builder().personaId(personaId).documentoId(documentoId).facultadId(facultadId)
                .numeroLegajo(0L).fecha(Tool.dateAbsoluteArgentina()).lectivoId(lectivoId).planId(planId)
                .carreraId(carreraId).tieneCarrera((byte) 1).geograficaId(geograficaId).contrasenha("")
                .intercambio((byte) 0).build());
    }

    @Override
    public Legajo ensurePreuniversitarioLegajo(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                               Integer lectivoId, Integer geograficaId) {
        return repository.findByFacultadIdAndPersonaIdAndDocumentoId(facultadId, personaId, documentoId)
                .orElseGet(() -> repository.save(Legajo.builder()
                        .personaId(personaId).documentoId(documentoId).facultadId(facultadId)
                        .numeroLegajo(0L).fecha(Tool.dateAbsoluteArgentina()).lectivoId(lectivoId)
                        .tieneCarrera((byte) 1).geograficaId(geograficaId).contrasenha("")
                        .intercambio((byte) 0).build()));
    }
}
