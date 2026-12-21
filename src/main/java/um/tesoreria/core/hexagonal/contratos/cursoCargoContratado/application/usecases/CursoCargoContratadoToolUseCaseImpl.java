package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.in.CursoCargoContratadoToolUseCase;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CursoCargoContratadoRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CursoCargoContratadoToolUseCaseImpl implements CursoCargoContratadoToolUseCase {

    private final CursoCargoContratadoRepository repository;

    @Override
    public List<CursoCargoData> findAllByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        return repository.findAllByCursoIdAndContratoId(cursoId, contratoId).stream().map(this::toData).toList();
    }

    @Override
    public List<CursoCargoData> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes).stream().map(this::toData).toList();
    }

    @Override
    public CursoCargoData findByCursoCargo(Long cursoCargoContratadoId) {
        return repository.findByCursoCargoContratadoId(cursoCargoContratadoId).map(this::toData)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Cannot find CursoCargoContratado " + cursoCargoContratadoId));
    }

    @Override
    public List<CursoCargoData> saveAll(List<CursoCargoData> cargos) {
        return repository.saveAll(cargos.stream().map(this::toDomain).toList()).stream().map(this::toData).toList();
    }

    @Override
    public void deleteAllByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        repository.deleteAllByCursoIdAndContratoId(cursoId, contratoId);
    }

    @Override
    public void deleteAllByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes) {
        repository.deleteAllByContratoIdAndAnhoAndMes(contratoId, anho, mes);
    }

    private CursoCargoData toData(CursoCargoContratado c) {
        return new CursoCargoData(c.getCursoCargoContratadoId(), c.getCursoId(), c.getAnho(), c.getMes(),
                c.getContratoId(), c.getPersonaId(), c.getDocumentoId(), c.getCargoTipoId(),
                c.getHorasSemanales(), c.getHorasTotales(), c.getDesignacionTipoId(), c.getCategoriaId(),
                c.getCursoCargoNovedadId(), c.getAcreditado());
    }

    private CursoCargoContratado toDomain(CursoCargoData c) {
        return CursoCargoContratado.builder()
                .cursoCargoContratadoId(c.cursoCargoContratadoId()).cursoId(c.cursoId())
                .anho(c.anho()).mes(c.mes()).contratoId(c.contratoId()).personaId(c.personaId())
                .documentoId(c.documentoId()).cargoTipoId(c.cargoTipoId())
                .horasSemanales(c.horasSemanales()).horasTotales(c.horasTotales())
                .designacionTipoId(c.designacionTipoId()).categoriaId(c.categoriaId())
                .cursoCargoNovedadId(c.cursoCargoNovedadId()).acreditado(c.acreditado()).build();
    }
}
