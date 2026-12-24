package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.persistence.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CursoCargoContratadoRepository;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.persistence.mapper.CursoCargoContratadoMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class JpaCursoCargoContratadoRepositoryAdapter implements CursoCargoContratadoRepository {

    private final JpaCursoCargoContratadoRepository jpaCursoCargoContratadoRepository;
    private final CursoCargoContratadoMapper cursoCargoContratadoMapper;

    @Override
    public List<CursoCargoContratado> findAllByContrato(Long contratoId, Integer anho, Integer mes,
                                                        BigDecimal personaId, Integer documentoId) {
        return jpaCursoCargoContratadoRepository
                .findAllByContratoIdAndAnhoAndMesAndPersonaIdAndDocumentoId(contratoId, anho, mes, personaId,
                        documentoId)
                .stream().map(cursoCargoContratadoMapper::toDomainModel).toList();
    }

    @Override
    public List<CursoCargoContratado> findAllByPersonaIdAndDocumentoIdAndAnhoAndMes(BigDecimal personaId,
                                                                                    Integer documentoId,
                                                                                    Integer anho, Integer mes) {
        return jpaCursoCargoContratadoRepository
                .findAllByPersonaIdAndDocumentoIdAndAnhoAndMes(personaId, documentoId, anho, mes).stream()
                .map(cursoCargoContratadoMapper::toDomainModel).toList();
    }

    @Override
    public List<CursoCargoContratado> findAllByCursoIdAndAnhoAndMes(Long cursoId, Integer anho, Integer mes) {
        return jpaCursoCargoContratadoRepository.findAllByCursoIdAndAnhoAndMes(cursoId, anho, mes).stream()
                .map(cursoCargoContratadoMapper::toDomainModel).toList();
    }

    @Override
    public List<CursoCargoContratado> findAllByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        return jpaCursoCargoContratadoRepository.findAllByCursoIdAndContratoId(cursoId, contratoId).stream()
                .map(cursoCargoContratadoMapper::toDomainModel).toList();
    }

    @Override
    public List<CursoCargoContratado> findAllByAnhoAndMes(Integer anho, Integer mes) {
        return jpaCursoCargoContratadoRepository.findAllByAnhoAndMes(anho, mes).stream()
                .map(cursoCargoContratadoMapper::toDomainModel).toList();
    }

    @Override
    public Optional<CursoCargoContratado> findByCursoCargoContratadoId(Long cursoCargoContratadoId) {
        return jpaCursoCargoContratadoRepository.findByCursoCargoContratadoId(cursoCargoContratadoId)
                .map(cursoCargoContratadoMapper::toDomainModel);
    }

    @Override
    public CursoCargoContratado save(CursoCargoContratado cargo) {
        return cursoCargoContratadoMapper.toDomainModel(
                jpaCursoCargoContratadoRepository.save(cursoCargoContratadoMapper.toEntity(cargo)));
    }

    @Override
    public List<CursoCargoContratado> saveAll(List<CursoCargoContratado> cargos) {
        return jpaCursoCargoContratadoRepository.saveAll(cargos.stream()
                        .map(cursoCargoContratadoMapper::toEntity).toList())
                .stream().map(cursoCargoContratadoMapper::toDomainModel).toList();
    }

    @Override
    public void deleteByCursoCargoContratadoId(Long cursoCargoContratadoId) {
        jpaCursoCargoContratadoRepository.deleteByCursoCargoContratadoId(cursoCargoContratadoId);
    }

    @Override
    public void deleteAllByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        jpaCursoCargoContratadoRepository.deleteAllByCursoIdAndContratoId(cursoId, contratoId);
    }

    @Override
    public void deleteAllByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes) {
        jpaCursoCargoContratadoRepository.deleteAllByContratoIdAndAnhoAndMes(contratoId, anho, mes);
    }
}
