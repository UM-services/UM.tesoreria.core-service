package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraAltaResumen;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieAlta;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieAltaRepository;

import java.util.List;

@Service("chequeraSerieAltaService")
@RequiredArgsConstructor
public class ChequeraSerieAltaService {

    private final ChequeraSerieAltaRepository repository;

    public List<ChequeraSerieAlta> findAllByLectivoIdAndFacultadIdAndGeograficaId(Integer lectivoId, Integer facultadId,
                                                                                 Integer geograficaId) {
        return repository.findAllByLectivoIdAndFacultadIdAndGeograficaId(lectivoId, facultadId, geograficaId);
    }

    public List<ChequeraAltaResumen> findAllByLectivoId(Integer lectivoId) {
        return repository.findAllResumenByLectivoId(lectivoId);
    }
}
