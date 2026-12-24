package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception.CursoCargoContratadoException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoCargoContratado;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.in.GetAllCargosByPersonaUseCase;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CursoCargoContratadoRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de aplicación de cursos/cargos contratados. Toda la persistencia se resuelve por el
 * puerto outbound del slice; no conoce entidades JPA ni repositorios de infraestructura.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class CursoCargoContratadoService implements GetAllCargosByPersonaUseCase {

    private final CursoCargoContratadoRepository repository;

    public List<CursoCargoContratado> findAllByPersona(BigDecimal personaId, Integer documentoId, Integer anho,
                                                       Integer mes) {
        log.debug("Processing CursoCargoContratadoService.findAllByPersona");
        return repository.findAllByPersonaIdAndDocumentoIdAndAnhoAndMes(personaId, documentoId, anho, mes);
    }

    public List<CursoCargoContratado> findAllByCurso(Long cursoId, Integer anho, Integer mes) {
        log.debug("Processing CursoCargoContratadoService.findAllByCurso");
        return repository.findAllByCursoIdAndAnhoAndMes(cursoId, anho, mes);
    }

    public List<CursoCargoContratado> findAllByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        return repository.findAllByCursoIdAndContratoId(cursoId, contratoId);
    }

    public List<CursoCargoContratado> findAllByPeriodo(Integer anho, Integer mes) {
        return repository.findAllByAnhoAndMes(anho, mes);
    }

    public CursoCargoContratado findByCursoCargo(Long cursoCargoContratadoId) {
        return repository.findByCursoCargoContratadoId(cursoCargoContratadoId)
                .orElseThrow(() -> new CursoCargoContratadoException(cursoCargoContratadoId));
    }

    public CursoCargoContratado add(CursoCargoContratado cursoCargoContratado) {
        return repository.save(cursoCargoContratado);
    }

    public CursoCargoContratado update(CursoCargoContratado nuevo, Long cursoCargoContratadoId) {
        CursoCargoContratado existente = repository.findByCursoCargoContratadoId(cursoCargoContratadoId)
                .orElseThrow(() -> new CursoCargoContratadoException(cursoCargoContratadoId));
        existente.setCursoId(nuevo.getCursoId());
        existente.setAnho(nuevo.getAnho());
        existente.setMes(nuevo.getMes());
        existente.setContratoId(nuevo.getContratoId());
        existente.setPersonaId(nuevo.getPersonaId());
        existente.setDocumentoId(nuevo.getDocumentoId());
        existente.setCargoTipoId(nuevo.getCargoTipoId());
        existente.setHorasSemanales(nuevo.getHorasSemanales());
        existente.setHorasTotales(nuevo.getHorasTotales());
        existente.setDesignacionTipoId(nuevo.getDesignacionTipoId());
        existente.setCategoriaId(nuevo.getCategoriaId());
        existente.setCursoCargoNovedadId(nuevo.getCursoCargoNovedadId());
        existente.setAcreditado(nuevo.getAcreditado());
        CursoCargoContratado guardado = repository.save(existente);
        log.debug("CursoCargoContratado actualizado: {}", guardado);
        return guardado;
    }

    @Transactional
    public void delete(Long cursoCargoContratadoId) {
        repository.deleteByCursoCargoContratadoId(cursoCargoContratadoId);
    }

    @Transactional
    public List<CursoCargoContratado> saveAll(List<CursoCargoContratado> cargos) {
        return repository.saveAll(cargos);
    }

    @Transactional
    public void deleteAllByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        repository.deleteAllByCursoIdAndContratoId(cursoId, contratoId);
    }

    @Transactional
    public void deleteByContratoAndPeriodo(Long contratoId, Integer anho, Integer mes) {
        repository.deleteAllByContratoIdAndAnhoAndMes(contratoId, anho, mes);
    }

    @Override
    public List<CursoCargoContratado> getAllCargosByPersona(Long contratoId, Integer anho, Integer mes,
                                                            BigDecimal personaId, Integer documentoId) {
        return repository.findAllByContrato(contratoId, anho, mes, personaId, documentoId);
    }

}
