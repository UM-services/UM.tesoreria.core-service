package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieOrden;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.GetChequeraSerieByPersonaUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetChequeraSerieByPersonaUseCaseImpl implements GetChequeraSerieByPersonaUseCase {

    private final ChequeraSerieRepository repository;
    private final ChequeraSerieGateway gateway;

    @Override
    public List<ChequeraSerie> getAllByPersona(BigDecimal personaId, Integer documentoId) {
        return repository.findAllByPersonaIdAndDocumentoId(personaId, documentoId, ChequeraSerieOrden.LECTIVO_DESC);
    }

    @Override
    public List<ChequeraSerie> getAllByPersonaExtended(BigDecimal personaId, Integer documentoId) {
        List<ChequeraSerie> chequeras = repository.findAllByPersonaIdAndDocumentoId(personaId, documentoId, ChequeraSerieOrden.LECTIVO_DESC);
        for (ChequeraSerie chequera : chequeras) {
            setDeuda(chequera);
        }
        return chequeras;
    }

    @Override
    public List<ChequeraSerie> getAllByPersonaLectivo(BigDecimal personaId, Integer documentoId, Integer lectivoId) {
        List<ChequeraSerie> chequeras = repository.findAllByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId, lectivoId);
        for (ChequeraSerie chequera : chequeras) {
            setUltimoEnvio(chequera);
        }
        return chequeras;
    }

    @Override
    public List<ChequeraSerie> getAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId) {
        return repository.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId(personaId, documentoId, facultadId, lectivoId);
    }

    @Override
    public List<ChequeraSerie> getAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(BigDecimal personaId, Integer documentoId, Integer facultadId, Integer lectivoId) {
        return repository.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual(personaId, documentoId, facultadId, lectivoId);
    }

    @Override
    public List<ChequeraSerie> getAllByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId, ChequeraSerieOrden orden) {
        return repository.findAllByPersonaIdAndDocumentoId(personaId, documentoId, orden);
    }

    @Override
    public List<ChequeraSerie> getAllByPersonaIdAndDocumentoId(BigDecimal personaId, Integer documentoId) {
        return repository.findAllByPersonaIdAndDocumentoId(personaId, documentoId, ChequeraSerieOrden.LECTIVO_DESC);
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
