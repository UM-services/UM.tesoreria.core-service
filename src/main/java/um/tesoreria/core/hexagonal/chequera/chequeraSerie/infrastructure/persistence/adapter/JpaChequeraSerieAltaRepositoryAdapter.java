package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraAltaResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAlta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAltaFull;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieAltaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieAltaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieAltaFullEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraSerieAltaMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieAltaFullRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieAltaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieAltaResumenRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.domicilio.domain.ports.in.GetDomicilioByUniqueUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaChequeraSerieAltaRepositoryAdapter implements ChequeraSerieAltaRepository {

    private final JpaChequeraSerieAltaRepository altaRepository;
    private final JpaChequeraSerieAltaResumenRepository resumenRepository;
    private final JpaChequeraSerieAltaFullRepository altaFullRepository;
    private final ChequeraSerieAltaMapper mapper;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;
    private final GetDomicilioByUniqueUseCase getDomicilioByUniqueUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetArancelTipoByIdUseCase getArancelTipoByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;

    @Override
    public List<ChequeraSerieAlta> findAllByLectivoIdAndFacultadIdAndGeograficaId(
            Integer lectivoId, Integer facultadId, Integer geograficaId) {
        List<ChequeraSerieAlta> result = new ArrayList<>();
        for (ChequeraSerieAltaEntity entity : altaRepository
                .findAllByLectivoIdAndFacultadIdAndGeograficaId(lectivoId, facultadId, geograficaId)) {
            result.add(enrich(mapper.toDomain(entity)));
        }
        return result;
    }

    @Override
    public List<ChequeraAltaResumen> findAllResumenByLectivoId(Integer lectivoId) {
        return resumenRepository.findAllByLectivoId(lectivoId).stream()
                .map(p -> ChequeraAltaResumen.builder()
                        .chequeraId(p.getChequeraId()).personaId(p.getPersonaId())
                        .documentoId(p.getDocumentoId()).facultadId(p.getFacultadId())
                        .tipoChequeraId(p.getTipoChequeraId()).chequeraSerieId(p.getChequeraSerieId())
                        .alternativaId(p.getAlternativaId()).lectivoId(p.getLectivoId())
                        .geograficaId(p.getGeograficaId()).build())
                .toList();
    }

    @Override
    public List<ChequeraSerieAltaFull> findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraId(
            Integer lectivoId, Integer facultadId, Integer geograficaId, Integer tipoChequeraId) {
        List<ChequeraSerieAltaFull> result = new ArrayList<>();
        for (ChequeraSerieAltaFullEntity entity : altaFullRepository
                .findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraId(
                        lectivoId, facultadId, geograficaId, tipoChequeraId)) {
            var domain = mapper.toDomain(entity);
            domain.setFacultadNombre(facultadNombre(domain.getFacultadId()));
            domain.setTipoChequeraNombre(tipoChequeraNombre(domain.getTipoChequeraId()));
            domain.setPersonaApellido(personaApellido(domain.getPersonaId(), domain.getDocumentoId()));
            domain.setPersonaNombre(personaNombre(domain.getPersonaId(), domain.getDocumentoId()));
            domain.setDomicilioEmailPersonal(emailPersonal(domain.getPersonaId(), domain.getDocumentoId()));
            domain.setDomicilioEmailInstitucional(emailInstitucional(domain.getPersonaId(), domain.getDocumentoId()));
            domain.setLectivoNombre(lectivoNombre(domain.getLectivoId()));
            domain.setArancelTipoDescripcion(arancelTipoDescripcion(domain.getArancelTipoId()));
            domain.setGeograficaNombre(geograficaNombre(domain.getGeograficaId()));
            result.add(domain);
        }
        return result;
    }

    private ChequeraSerieAlta enrich(ChequeraSerieAlta d) {
        d.setFacultadNombre(facultadNombre(d.getFacultadId()));
        d.setTipoChequeraNombre(tipoChequeraNombre(d.getTipoChequeraId()));
        d.setPersonaApellido(personaApellido(d.getPersonaId(), d.getDocumentoId()));
        d.setPersonaNombre(personaNombre(d.getPersonaId(), d.getDocumentoId()));
        d.setDomicilioEmailPersonal(emailPersonal(d.getPersonaId(), d.getDocumentoId()));
        d.setDomicilioEmailInstitucional(emailInstitucional(d.getPersonaId(), d.getDocumentoId()));
        d.setLectivoNombre(lectivoNombre(d.getLectivoId()));
        d.setArancelTipoDescripcion(arancelTipoDescripcion(d.getArancelTipoId()));
        d.setGeograficaNombre(geograficaNombre(d.getGeograficaId()));
        return d;
    }

    private String facultadNombre(Integer id) {
        if (id == null) return null;
        var found = getFacultadByIdUseCase.getById(id);
        return found.map(f -> f.getNombre()).orElse(null);
    }

    private String tipoChequeraNombre(Integer id) {
        if (id == null) return null;
        var found = getTipoChequeraByIdUseCase.getTipoChequeraById(id);
        return found.map(t -> t.getNombre()).orElse(null);
    }

    private String personaApellido(java.math.BigDecimal personaId, Integer documentoId) {
        if (personaId == null || documentoId == null) return null;
        try {
            return getPersonaByUniqueUseCase.findByUnique(personaId, documentoId).getApellido();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String personaNombre(java.math.BigDecimal personaId, Integer documentoId) {
        if (personaId == null || documentoId == null) return null;
        try {
            return getPersonaByUniqueUseCase.findByUnique(personaId, documentoId).getNombre();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String emailPersonal(java.math.BigDecimal personaId, Integer documentoId) {
        if (personaId == null || documentoId == null) return null;
        try {
            var d = getDomicilioByUniqueUseCase.getDomicilioByUnique(personaId, documentoId);
            return d == null ? null : d.getEmailPersonal();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String emailInstitucional(java.math.BigDecimal personaId, Integer documentoId) {
        if (personaId == null || documentoId == null) return null;
        try {
            var d = getDomicilioByUniqueUseCase.getDomicilioByUnique(personaId, documentoId);
            return d == null ? null : d.getEmailInstitucional();
        } catch (RuntimeException e) {
            return null;
        }
    }

    private String lectivoNombre(Integer id) {
        if (id == null) return null;
        var found = getLectivoByIdUseCase.getLectivoById(id);
        return found.map(l -> l.getNombre()).orElse(null);
    }

    private String arancelTipoDescripcion(Integer id) {
        if (id == null) return null;
        var found = getArancelTipoByIdUseCase.getArancelTipoById(id);
        return found.map(a -> a.getDescripcion()).orElse(null);
    }

    private String geograficaNombre(Integer id) {
        if (id == null) return null;
        var found = getGeograficaByIdUseCase.getGeograficaById(id);
        return found.map(g -> g.getNombre()).orElse(null);
    }
}
