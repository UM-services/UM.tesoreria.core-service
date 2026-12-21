package um.tesoreria.core.hexagonal.contratos.contrato.domain.ports.out;

import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoBeneficiarioData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoCursoCargoData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoDocumentoData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoDomicilioData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoPersonaData;
import um.tesoreria.core.hexagonal.contratos.contrato.domain.model.ContratoProvinciaData;

import java.math.BigDecimal;
import java.util.List;

public interface ContratoExternoGateway {
    List<ContratoPersonaData> findAllPersonasSantander();
    ContratoPersonaData findPersona(BigDecimal personaId, Integer documentoId);
    ContratoBeneficiarioData findBeneficiario(Long personaUniqueId);
    ContratoDomicilioData findDomicilio(BigDecimal personaId, Integer documentoId);
    ContratoProvinciaData findProvincia(Integer facultadId, Integer provinciaId);
    ContratoDocumentoData findDocumento(Integer documentoId);
    void validarFacultad(Integer facultadId);
    String findSedeNombre(Integer geograficaId);

    List<ContratoCursoCargoData> findCursosByCursoIdAndContratoId(Long cursoId, Long contratoId);
    List<ContratoCursoCargoData> findCursosByAnhoAndMes(Integer anho, Integer mes);
    ContratoCursoCargoData findCurso(Long cursoCargoContratadoId);
    List<ContratoCursoCargoData> saveCursos(List<ContratoCursoCargoData> cargos);
    void deleteCursosByCursoIdAndContratoId(Long cursoId, Long contratoId);
    void deleteCursosByContratoIdAndAnhoAndMes(Long contratoId, Integer anho, Integer mes);
}
