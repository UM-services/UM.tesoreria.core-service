package um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraPreuniv;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraPreunivRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.mapper.ChequeraViewMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraPreunivRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetFacultadByIdUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetGeograficaByIdUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetLectivoByIdUseCase;
import um.tesoreria.core.hexagonal.personas.persona.domain.ports.in.GetPersonaByUniqueUseCase;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ChequeraPreunivRepositoryAdapter implements ChequeraPreunivRepository {
    private final JpaChequeraPreunivRepository repository;
    private final ChequeraViewMapper mapper;
    private final GetFacultadByIdUseCase getFacultadByIdUseCase;
    private final GetGeograficaByIdUseCase getGeograficaByIdUseCase;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;
    private final GetLectivoByIdUseCase getLectivoByIdUseCase;
    private final GetArancelTipoByIdUseCase getArancelTipoByIdUseCase;
    private final GetPersonaByUniqueUseCase getPersonaByUniqueUseCase;

    @Override
    public List<ChequeraPreuniv> findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaKeyIn(
            Integer facultadId, Integer lectivoId, Integer geograficaId, List<String> personaKeys) {
        return repository.findAllByFacultadIdAndLectivoIdAndGeograficaIdAndPersonaKeyIn(facultadId,
                lectivoId, geograficaId, personaKeys).stream().map(mapper::toDomain).peek(this::enrich).toList();
    }

    @Override
    public List<ChequeraPreuniv> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId) {
        return repository.findAllByFacultadIdAndLectivoId(facultadId, lectivoId).stream()
                .map(mapper::toDomain).peek(this::enrich).toList();
    }

    private void enrich(ChequeraPreuniv c) {
        getFacultadByIdUseCase.getById(c.getFacultadId())
                .ifPresent(f -> c.setFacultadNombre(f.getNombre()));
        getGeograficaByIdUseCase.getGeograficaById(c.getGeograficaId())
                .ifPresent(g -> c.setGeograficaNombre(g.getNombre()));
        getTipoChequeraByIdUseCase.getTipoChequeraById(c.getTipoChequeraId())
                .ifPresent(t -> c.setTipoChequeraNombre(t.getNombre()));
        getLectivoByIdUseCase.getLectivoById(c.getLectivoId())
                .ifPresent(l -> c.setLectivoNombre(l.getNombre()));
        getArancelTipoByIdUseCase.getArancelTipoById(c.getArancelTipoId())
                .ifPresent(a -> c.setArancelTipoDescripcion(a.getDescripcion()));
        try {
            var p = getPersonaByUniqueUseCase.findByUnique(c.getPersonaId(), c.getDocumentoId());
            c.setPersonaApellido(p.getApellido());
            c.setPersonaNombre(p.getNombre());
        } catch (RuntimeException e) {
            c.setPersonaApellido("");
            c.setPersonaNombre("");
        }
    }
}
