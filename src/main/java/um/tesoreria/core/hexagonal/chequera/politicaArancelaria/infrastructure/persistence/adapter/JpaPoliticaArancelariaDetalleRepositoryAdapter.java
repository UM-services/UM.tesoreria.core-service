package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalle;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetalleFiltro;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.model.PoliticaArancelariaDetallePage;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.domain.ports.out.PoliticaArancelariaDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.entity.PoliticaArancelariaDetalleEntity;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.mapper.PoliticaArancelariaJobMapper;
import um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.persistence.repository.JpaPoliticaArancelariaDetalleRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JpaPoliticaArancelariaDetalleRepositoryAdapter implements PoliticaArancelariaDetalleRepository {

    private static final int MAX_PAGE = 500;

    private final JpaPoliticaArancelariaDetalleRepository repository;
    private final PoliticaArancelariaJobMapper mapper;

    @Override
    public void saveAll(List<PoliticaArancelariaDetalle> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return;
        }
        repository.saveAll(detalles.stream().map(mapper::toEntity).toList());
    }

    @Override
    public PoliticaArancelariaDetallePage findPage(Long jobId, PoliticaArancelariaDetalleFiltro filtro) {
        PoliticaArancelariaDetalleFiltro page = filtro == null
                ? PoliticaArancelariaDetalleFiltro.first() : filtro;
        int size = page.size() == null ? 200 : Math.min(Math.max(1, page.size()), MAX_PAGE);
        long after = page.afterDetalleId() == null ? 0L : page.afterDetalleId();
        PageRequest request = PageRequest.of(0, size + 1);

        List<PoliticaArancelariaDetalleEntity> entities = page.estado() == null
                ? repository.findAllByJobIdAndDetalleIdGreaterThanOrderByDetalleIdAsc(jobId, after, request)
                : repository.findAllByJobIdAndEstadoAndDetalleIdGreaterThanOrderByDetalleIdAsc(
                        jobId, page.estado(), after, request);

        boolean hasMore = entities.size() > size;
        List<PoliticaArancelariaDetalle> items = entities.stream()
                .limit(size)
                .map(mapper::toDomain)
                .toList();
        Long nextAfter = items.isEmpty() ? null : items.get(items.size() - 1).getDetalleId();
        return new PoliticaArancelariaDetallePage(items, hasMore, nextAfter);
    }
}
