package um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.consultas.domain.model.CuotaActiva;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.CuotaActivaRepository;
import um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.mapper.CuotaActivaMapper;
import um.tesoreria.core.hexagonal.consultas.infrastructure.persistence.repository.JpaCuotaActivaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaCuotaActivaRepositoryAdapter implements CuotaActivaRepository {

    private final JpaCuotaActivaRepository repository;
    private final CuotaActivaMapper mapper;

    @Override
    public List<CuotaActiva> findAllByMesAndAnho(Integer mes, Integer anho) {
        return repository.findAllByMesAndAnho(mes, anho).stream()
                .map(mapper::toDomainModel).toList();
    }

}
