package um.tesoreria.core.hexagonal.personas.persona.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.in.FindTesoreriaEstadoByUniqueUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByFechaUseCase;
import um.tesoreria.core.hexagonal.personas.legajo.domain.ports.in.FindLegajoByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaEstadoTesoreria;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaLectivo;
import um.tesoreria.core.hexagonal.personas.persona.domain.model.PersonaSetup;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.out.PersonaReferenciaGateway;
import um.tesoreria.core.hexagonal.setup.domain.ports.in.GetLastSetupUseCase;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PersonaReferenciaGatewayAdapter implements PersonaReferenciaGateway {

    private final FindTesoreriaEstadoByUniqueUseCase findTesoreriaEstadoByUniqueUseCase;
    private final GetLectivoByFechaUseCase getLectivoByFechaUseCase;
    private final GetLastSetupUseCase getLastSetupUseCase;
    private final FindLegajoByUniqueUseCase findLegajoByUniqueUseCase;

    @Override
    public Optional<PersonaEstadoTesoreria> findTesoreriaEstado(Integer facultadId, BigDecimal personaId,
                                                                Integer documentoId) {
        return findTesoreriaEstadoByUniqueUseCase.findByUnique(facultadId, personaId, documentoId)
                .map(estado -> PersonaEstadoTesoreria.builder()
                        .tesoreriaEstadoId(estado.getTesoreriaEstadoId())
                        .manual(estado.getManual())
                        .fechaTope(estado.getFechaTope())
                        .build());
    }

    @Override
    public PersonaLectivo findLectivoByFecha(OffsetDateTime fecha) {
        var lectivo = getLectivoByFechaUseCase.getLectivoByFecha(fecha)
                .orElseThrow(() -> new IllegalStateException("No existe lectivo para la fecha " + fecha));
        return PersonaLectivo.builder()
                .lectivoId(lectivo.getLectivoId())
                .build();
    }

    @Override
    public PersonaSetup findLastSetupOrFail() {
        var setup = getLastSetupUseCase.getLastSetup()
                .orElseThrow(() -> new IllegalStateException("No existe configuración de setup"));
        return PersonaSetup.builder()
                .cuotasPermitidas(setup.getCuotasPermitidas())
                .build();
    }

    @Override
    public boolean esCarreraChequeraUnica(Integer facultadId, BigDecimal personaId, Integer documentoId) {
        return findLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId(facultadId, personaId,
                        documentoId)
                .map(legajo -> {
                    var carrera = legajo.getCarrera();
                    return carrera != null && carrera.getChequeraunica() == 1;
                })
                .orElse(false);
    }

}
