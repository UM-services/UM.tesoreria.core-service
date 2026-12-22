package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePage;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSeriePageRequest;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieGateway;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ChequerasPorUsuarioService {

    public static class InvalidQueryException extends RuntimeException {
        public InvalidQueryException() {
            super("Parámetros de consulta inválidos");
        }
    }

    private final ChequeraSerieGateway gateway;
    private final ChequeraSerieRepository chequeraRepository;

    public Page<ChequeraSerie> findAll(Long userId, Integer lectivoId, BigDecimal personaId,
                                       Integer documentoId, int page, int size) {
        if (userId == null || userId <= 0 || lectivoId == null || lectivoId <= 0
                || page < 0 || size < 1 || size > 100
                || ((personaId == null) != (documentoId == null))
                || (personaId != null && personaId.signum() <= 0)
                || (documentoId != null && documentoId <= 0)) {
            throw new InvalidQueryException();
        }

        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "chequeraId"));
        var request = new ChequeraSeriePageRequest(page, size, null);
        List<Integer> facultadIds = gateway.findFacultadIdsByUserId(userId).stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (facultadIds.isEmpty()) {
            return Page.empty(pageable);
        }

        ChequeraSeriePage chequeras = personaId == null
                ? chequeraRepository.findAllByLectivoIdAndFacultadIdIn(lectivoId, facultadIds, request)
                : chequeraRepository.findAllByLectivoIdAndFacultadIdInAndPersonaIdAndDocumentoId(
                        lectivoId, facultadIds, personaId, documentoId, request);

        List<ChequeraSerie> content = chequeras.content().stream().map(chequera -> {
            var deuda = gateway.calcularDeuda(chequera);
            chequera.setImporteDeuda(deuda.deuda());
            chequera.setCuotasDeuda(deuda.cuotas());
            return chequera;
        }).toList();
        return new PageImpl<>(content, pageable, chequeras.totalElements());
    }
}
