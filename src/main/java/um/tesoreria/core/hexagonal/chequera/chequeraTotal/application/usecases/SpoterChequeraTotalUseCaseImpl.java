package um.tesoreria.core.hexagonal.chequera.chequeraTotal.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.SpoterChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.out.ChequeraTotalRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SpoterChequeraTotalUseCaseImpl implements SpoterChequeraTotalUseCase {
    private final ChequeraTotalRepository repository;

    @Override
    public void saveAll(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, List<TotalData> items) {
        repository.saveAll(items.stream().map(i -> ChequeraTotal.builder().facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId).chequeraSerieId(chequeraSerieId).productoId(i.productoId())
                .total(i.total()).pagado(i.pagado()).build()).toList());
    }
}
