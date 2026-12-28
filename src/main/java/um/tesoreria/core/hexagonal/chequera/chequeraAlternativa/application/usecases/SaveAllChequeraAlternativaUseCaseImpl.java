package um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.in.SaveAllChequeraAlternativaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.ports.out.ChequeraAlternativaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraAlternativa.domain.model.ChequeraAlternativa;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SaveAllChequeraAlternativaUseCaseImpl implements SaveAllChequeraAlternativaUseCase {
    private final ChequeraAlternativaRepository repository;

    @Override
    public List<ChequeraAlternativa> saveAllChequeraAlternativa(List<ChequeraAlternativa> chequeraAlternativas) {
        return repository.saveAll(chequeraAlternativas);
    }

    @Override
    public List<ChequeraAlternativa> saveAllDatos(List<NuevaChequeraAlternativa> datos) {
        if (datos == null || datos.isEmpty()) {
            return List.of();
        }
        return repository.saveAll(datos.stream().map(dato -> ChequeraAlternativa.builder()
                .facultadId(dato.facultadId())
                .tipoChequeraId(dato.tipoChequeraId())
                .chequeraSerieId(dato.chequeraSerieId())
                .productoId(dato.productoId())
                .alternativaId(dato.alternativaId())
                .titulo(dato.titulo() == null ? "" : dato.titulo())
                .cuotas(dato.cuotas())
                .build()).toList());
    }
}
