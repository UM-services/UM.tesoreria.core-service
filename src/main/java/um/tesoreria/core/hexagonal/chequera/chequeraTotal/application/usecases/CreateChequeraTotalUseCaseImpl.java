package um.tesoreria.core.hexagonal.chequera.chequeraTotal.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.model.ChequeraTotal;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.in.CreateChequeraTotalUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraTotal.domain.ports.out.ChequeraTotalRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CreateChequeraTotalUseCaseImpl implements CreateChequeraTotalUseCase {

    private final ChequeraTotalRepository repository;

    @Override
    public List<ChequeraTotal> createAll(List<ChequeraTotal> chequeraTotals) {
        return repository.saveAll(chequeraTotals);
    }

    @Override
    public List<ChequeraTotal> createAllDatos(List<NuevaChequeraTotal> datos) {
        if (datos == null || datos.isEmpty()) {
            return List.of();
        }
        return repository.saveAll(datos.stream().map(dato -> ChequeraTotal.builder()
                .facultadId(dato.facultadId())
                .tipoChequeraId(dato.tipoChequeraId())
                .chequeraSerieId(dato.chequeraSerieId())
                .productoId(dato.productoId())
                .total(dato.total())
                .pagado(dato.pagado())
                .build()).toList());
    }
}
