package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraFacultadLectivoGeograficaCantidad;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.out.TipoChequeraFacultadLectivoGeograficaCantidadRepository;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper.TipoChequeraFacultadLectivoGeograficaCantidadMapper;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.repository.JpaTipoChequeraFacultadLectivoGeograficaCantidadRepository;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaTipoChequeraFacultadLectivoGeograficaCantidadRepositoryAdapter
        implements TipoChequeraFacultadLectivoGeograficaCantidadRepository {

    private final JpaTipoChequeraFacultadLectivoGeograficaCantidadRepository jpaRepository;
    private final TipoChequeraFacultadLectivoGeograficaCantidadMapper mapper;

    @Override
    public List<TipoChequeraFacultadLectivoGeograficaCantidad> findAllByFacultadIdAndLectivoIdAndGeograficaId(
            int facultadId, int lectivoId, int geograficaId) {
        return jpaRepository.findAllByFacultadIdAndLectivoIdAndGeograficaId(facultadId, lectivoId, geograficaId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

}
