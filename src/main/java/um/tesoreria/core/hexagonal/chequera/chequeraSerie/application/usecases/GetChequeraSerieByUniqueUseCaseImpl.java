package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByUniqueUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieByUniqueUseCaseImpl implements GetChequeraSerieByUniqueUseCase {

    private final ChequeraSerieRepository repository;
    private final ChequeraSerieGateway gateway;

    @Override
    public Optional<ChequeraSerie> getByUnique(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return repository.findByFacultadIdAndTipoChequeraIdAndChequeraSerieId(facultadId, tipoChequeraId, chequeraSerieId)
                .map(chequera -> {
                    setUltimoEnvio(chequera);
                    return chequera;
                });
    }

    @Override
    public Optional<ChequeraSerie> getByUniqueExtended(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        return getByUnique(facultadId, tipoChequeraId, chequeraSerieId)
                .map(chequera -> {
                    setDeuda(chequera);
                    return chequera;
                });
    }

    private void setDeuda(ChequeraSerie chequera) {
        var deuda = gateway.calcularDeuda(chequera);
        chequera.setCuotasDeuda(deuda.cuotas());
        chequera.setImporteDeuda(deuda.deuda());
    }

    private void setUltimoEnvio(ChequeraSerie chequera) {
        var ultimoEnvio = gateway.findUltimoEnvio(
                chequera.getFacultadId(),
                chequera.getTipoChequeraId(),
                chequera.getChequeraSerieId()
        ).orElse(null);

        chequera.setUltimoEnvio(ultimoEnvio);
    }
}
