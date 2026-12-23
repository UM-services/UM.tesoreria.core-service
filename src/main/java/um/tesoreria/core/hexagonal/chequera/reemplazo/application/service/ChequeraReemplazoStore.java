package um.tesoreria.core.hexagonal.chequera.reemplazo.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.reemplazo.application.exception.ChequeraReemplazoException;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraAlternativaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraCuotaReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraPagoReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraSerieReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.model.ChequeraTotalReemplazo;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoGateway;
import um.tesoreria.core.hexagonal.chequera.reemplazo.domain.ports.out.ChequeraReemplazoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ChequeraReemplazoStore {

    private final ChequeraReemplazoRepository reemplazoRepository;
    private final ChequeraReemplazoGateway gateway;

    public Optional<ChequeraSerieReemplazo> findSerieReemplazo(Integer facultadId, Integer tipoChequeraId,
                                                               Long chequeraSerieId) {
        return reemplazoRepository.findSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public ChequeraSerieReemplazo findSerieReemplazoById(Long chequeraReemplazoId) {
        return reemplazoRepository.findSerieById(chequeraReemplazoId)
                .orElseThrow(() -> new ChequeraReemplazoException(chequeraReemplazoId));
    }

    public List<ChequeraSerieReemplazo> findReemplazadas(BigDecimal personaId, Integer documentoId,
                                                         Integer lectivoId) {
        return reemplazoRepository.findSeriesByPersonaIdAndDocumentoIdAndLectivoId(personaId, documentoId, lectivoId);
    }

    public void copiar(ChequeraSerieReemplazo serie) {
        Integer facultadId = serie.getFacultadId();
        Integer tipoChequeraId = serie.getTipoChequeraId();
        Long chequeraSerieId = serie.getChequeraSerieId();
        reemplazoRepository.saveSerie(serie);

        for (ChequeraTotalReemplazo total : gateway.findTotales(facultadId, tipoChequeraId, chequeraSerieId)) {
            reemplazoRepository.saveTotal(total);
        }
        for (ChequeraAlternativaReemplazo alternativa : gateway.findAlternativas(facultadId, tipoChequeraId,
                chequeraSerieId)) {
            reemplazoRepository.saveAlternativa(alternativa);
        }
        for (ChequeraCuotaReemplazo cuota : gateway.findCuotas(facultadId, tipoChequeraId, chequeraSerieId)) {
            reemplazoRepository.saveCuota(cuota);
        }
        for (ChequeraPagoReemplazo pago : gateway.findPagos(facultadId, tipoChequeraId, chequeraSerieId)) {
            reemplazoRepository.savePago(pago);
        }
    }

    public void restaurar(ChequeraSerieReemplazo reemplazo) {
        Integer facultadId = reemplazo.getFacultadId();
        Integer tipoChequeraId = reemplazo.getTipoChequeraId();
        Long chequeraSerieId = reemplazo.getChequeraSerieId();

        Long chequeraId = gateway.crearSerie(reemplazo);

        List<ChequeraTotalReemplazo> totales = reemplazoRepository
                .findTotalesByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        if (!totales.isEmpty()) {
            gateway.crearTotales(facultadId, tipoChequeraId, chequeraSerieId, totales);
        }

        List<ChequeraAlternativaReemplazo> alternativas = reemplazoRepository
                .findAlternativasByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        if (!alternativas.isEmpty()) {
            gateway.crearAlternativas(facultadId, tipoChequeraId, chequeraSerieId, alternativas);
        }

        List<ChequeraCuotaReemplazo> cuotas = reemplazoRepository
                .findCuotasByChequera(facultadId, tipoChequeraId, chequeraSerieId).stream()
                .filter(Objects::nonNull)
                .toList();
        if (!cuotas.isEmpty()) {
            gateway.crearCuotas(chequeraId, cuotas);
        }

        List<ChequeraPagoReemplazo> pagos = reemplazoRepository
                .findPagosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        if (!pagos.isEmpty()) {
            gateway.crearPagos(pagos);
        }

        borrarReemplazo(facultadId, tipoChequeraId, chequeraSerieId);
    }

    public void borrarReemplazo(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId) {
        reemplazoRepository.deletePagosByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteCuotasByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteAlternativasByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteTotalesByChequera(facultadId, tipoChequeraId, chequeraSerieId);
        reemplazoRepository.deleteSerieByUnique(facultadId, tipoChequeraId, chequeraSerieId);
    }
}
