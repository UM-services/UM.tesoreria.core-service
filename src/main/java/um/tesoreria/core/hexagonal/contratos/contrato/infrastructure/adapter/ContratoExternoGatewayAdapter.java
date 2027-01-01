package um.tesoreria.core.hexagonal.contratos.contrato.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoBeneficiarioData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoCursoCargoData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoDocumentoData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoDomicilioData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPersonaData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoProvinciaData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out.ContratoExternoGateway;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.in.CursoCargoContratadoToolUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.provincia.domain.ports.in.FindProvinciaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.documento.domain.ports.in.GetDocumentoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.FindAllSantanderUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.personaBeneficiario.domain.ports.in.PersonaBeneficiarioUseCase;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ContratoExternoGatewayAdapter implements ContratoExternoGateway {

    private final FindAllSantanderUseCase findAllSantanderUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final PersonaBeneficiarioUseCase personaBeneficiarioUseCase;
    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    private final FindProvinciaByUniqueUseCase findProvinciaByUniqueUseCase;
    private final GetDocumentoByIdUseCase getDocumentoByIdUseCase;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final CursoCargoContratadoToolUseCase cursoCargoUseCase;

    @Override
    public List<ContratoPersonaData> findAllPersonasSantander() {
        return findAllSantanderUseCase.findAllSantander().stream()
                .map(p -> new ContratoPersonaData(p.getUniqueId(), p.getPersonaId(), p.getDocumentoId(),
                        p.getApellido(), p.getNombre(), p.getSexo(), p.getCuit(), p.getCbu()))
                .toList();
    }

    @Override
    public ContratoPersonaData findPersona(BigDecimal personaId, Integer documentoId) {
        var p = getPersonaByUniqueUseCase.findByUnique(personaId, documentoId);
        return new ContratoPersonaData(p.getUniqueId(), p.getPersonaId(), p.getDocumentoId(), p.getApellido(),
                p.getNombre(), p.getSexo(), p.getCuit(), p.getCbu());
    }

    @Override
    public ContratoBeneficiarioData findBeneficiario(Long personaUniqueId) {
        var b = personaBeneficiarioUseCase.findByPersonaUniqueId(personaUniqueId);
        return new ContratoBeneficiarioData(b.getDocumento(), b.getApellidoNombre(), b.getCuit(), b.getCbu());
    }

    @Override
    public ContratoDomicilioData findDomicilio(BigDecimal personaId, Integer documentoId) {
        var d = getDomicilioByUniqueUseCase.getDomicilioByUnique(personaId, documentoId);
        return new ContratoDomicilioData(d.getCalle(), d.getPuerta(), d.getPiso(), d.getDpto(),
                d.getCodigoPostal(), d.getTelefono(), d.getProvinciaId());
    }

    @Override
    public ContratoProvinciaData findProvincia(Integer facultadId, Integer provinciaId) {
        return findProvinciaByUniqueUseCase.findByUnique(facultadId, provinciaId)
                .map(p -> new ContratoProvinciaData(p.getCodigosantander()))
                .orElseThrow(() -> new IllegalStateException(
                        "Cannot find Provincia " + facultadId + "/" + provinciaId));
    }

    @Override
    public ContratoDocumentoData findDocumento(Integer documentoId) {
        return getDocumentoByIdUseCase.getDocumentoById(documentoId)
                .map(d -> new ContratoDocumentoData(d.getNombre()))
                .orElseThrow(() -> new IllegalStateException("Cannot find Documento " + documentoId));
    }

    @Override
    public void validarFacultad(Integer facultadId) {
        if (getFacultadByIdUseCase.getById(facultadId).isEmpty()) {
            throw new IllegalStateException("Cannot find Facultad " + facultadId);
        }
    }

    @Override
    public String findSedeNombre(Integer geograficaId) {
        return getGeograficaByIdUseCase.getGeograficaById(geograficaId)
                .map(g -> g.getNombre()).orElse("");
    }

    @Override
    public List<ContratoCursoCargoData> findCursosByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        return cursoCargoUseCase.findAllByCursoIdAndContratoId(cursoId, contratoId).stream()
                .map(this::toCurso).toList();
    }

    @Override
    public List<ContratoCursoCargoData> findCursosByAnhoAndMes(Integer anho, Integer mes) {
        return cursoCargoUseCase.findAllByAnhoAndMes(anho, mes).stream().map(this::toCurso).toList();
    }

    @Override
    public ContratoCursoCargoData findCurso(Long cursoCargoContratadoId) {
        return toCurso(cursoCargoUseCase.findByCursoCargo(cursoCargoContratadoId));
    }

    @Override
    public List<ContratoCursoCargoData> saveCursos(List<ContratoCursoCargoData> cargos) {
        return cursoCargoUseCase.saveAll(cargos.stream().map(this::toCursoData).toList()).stream()
                .map(this::toCurso).toList();
    }

    @Override
    public void deleteCursosByCursoIdAndContratoId(Long cursoId, Long contratoId) {
        cursoCargoUseCase.deleteAllByCursoIdAndContratoId(cursoId, contratoId);
    }

    @Override
    public void deleteCursosByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes) {
        cursoCargoUseCase.deleteAllByContratoIdAndAnhoAndMes(contratoId, anho, mes);
    }

    private ContratoCursoCargoData toCurso(CursoCargoContratadoToolUseCase.CursoCargoData c) {
        return new ContratoCursoCargoData(c.cursoCargoContratadoId(), c.cursoId(), c.anho(), c.mes(),
                c.contratoId(), c.personaId(), c.documentoId(), c.cargoTipoId(), c.horasSemanales(),
                c.horasTotales(), c.designacionTipoId(), c.categoriaId(), c.cursoCargoNovedadId(),
                c.acreditado());
    }

    private CursoCargoContratadoToolUseCase.CursoCargoData toCursoData(ContratoCursoCargoData c) {
        return new CursoCargoContratadoToolUseCase.CursoCargoData(c.cursoCargoContratadoId(), c.cursoId(),
                c.anho(), c.mes(), c.contratoId(), c.personaId(), c.documentoId(), c.cargoTipoId(),
                c.horasSemanales(), c.horasTotales(), c.designacionTipoId(), c.categoriaId(),
                c.cursoCargoNovedadId(), c.acreditado());
    }
}
