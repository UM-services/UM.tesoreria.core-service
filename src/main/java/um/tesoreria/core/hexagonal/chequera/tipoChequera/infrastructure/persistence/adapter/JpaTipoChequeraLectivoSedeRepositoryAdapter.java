package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraLectivoSede;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraLectivoSedeRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper.TipoChequeraViewMapper;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository.JpaTipoChequeraLectivoSedeRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaTipoChequeraLectivoSedeRepositoryAdapter implements TipoChequeraLectivoSedeRepository {

    private final JpaTipoChequeraLectivoSedeRepository jpaRepository;
    private final TipoChequeraViewMapper mapper;

    @Override
    public List<TipoChequeraLectivoSede> findAllByFacultadIdAndLectivoId(Integer facultadId, Integer lectivoId) {
        return jpaRepository.findAllByFacultadIdAndLectivoId(facultadId, lectivoId).stream()
                .map(mapper::toDomain).toList();
    }

    @Override
    public List<TipoChequeraLectivoSede> findAllByFacultadIdAndLectivoIdAndGeograficaId(Integer facultadId,
                                                                                      Integer lectivoId,
                                                                                      Integer geograficaId) {
        return jpaRepository.findAllByFacultadIdAndLectivoIdAndGeograficaId(facultadId, lectivoId, geograficaId)
                .stream().map(mapper::toDomain).toList();
    }
}
