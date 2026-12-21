package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SpoterChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out.ChequeraAlternativaRepository;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SpoterChequeraAlternativaUseCaseImpl implements SpoterChequeraAlternativaUseCase {
    private final ChequeraAlternativaRepository repository;

    @Override
    public void saveAll(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, List<AlternativaData> items) {
        repository.saveAll(items.stream().map(i -> ChequeraAlternativa.builder().facultadId(facultadId)
                .tipoChequeraId(tipoChequeraId).chequeraSerieId(chequeraSerieId).productoId(i.productoId())
                .alternativaId(i.alternativaId()).titulo(i.titulo()).cuotas(i.cuotas()).build()).toList());
    }
}
