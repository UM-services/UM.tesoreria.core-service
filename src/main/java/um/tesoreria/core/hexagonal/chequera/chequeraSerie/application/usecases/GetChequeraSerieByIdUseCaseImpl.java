package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieByIdUseCaseImpl implements GetChequeraSerieByIdUseCase {

    private final ChequeraSerieRepository repository;
    private final ChequeraSerieGateway gateway;

    @Override
    public Optional<ChequeraSerie> getById(Long chequeraId) {
        return repository.findByChequeraId(chequeraId)
                .map(this::setUltimoEnvio);
    }

    @Override
    public Optional<ChequeraSerie> getByIdExtended(Long chequeraId) {
        return repository.findByChequeraId(chequeraId)
                .map(chequera -> {
                    var deuda = gateway.calcularDeuda(chequera);
                    chequera.setCuotasDeuda(deuda.cuotas());
                    chequera.setImporteDeuda(deuda.deuda());
                    return setUltimoEnvio(chequera);
                });
    }

    private ChequeraSerie setUltimoEnvio(ChequeraSerie chequera) {
        var ultimoEnvio = gateway.findUltimoEnvio(
                chequera.getFacultadId(),
                chequera.getTipoChequeraId(),
                chequera.getChequeraSerieId()
        ).orElse(null);

        chequera.setUltimoEnvio(ultimoEnvio);
        return chequera;
    }
}
