package um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.model.TesoreriaEstadoFacultad;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.in.SaveTesoreriaEstadoUseCase;
import um.tesoreria.core.hexagonal.extern.facultad.tesoreriaEstado.domain.ports.out.TesoreriaEstadoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Component
@RequiredArgsConstructor
public class SaveTesoreriaEstadoUseCaseImpl implements SaveTesoreriaEstadoUseCase {

    private final TesoreriaEstadoRepository repository;

    @Override
    public TesoreriaEstadoFacultad save(Integer facultadId, BigDecimal personaId, Integer documentoId,
                                        BigDecimal deuda, Byte manual, String observaciones, OffsetDateTime fechaTope) {
        return repository.save(TesoreriaEstadoFacultad.builder()
                .facultadId(facultadId)
                .personaId(personaId)
                .documentoId(documentoId)
                .deuda(deuda)
                .manual(manual)
                .observaciones(observaciones)
                .fechaTope(fechaTope)
                .build());
    }
}
