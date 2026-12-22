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

/**
 * Estado de chequeras limitado a las asignaciones completas del usuario: facultad, sede geográfica y
 * clase de chequera ({@code usuario_chequera_facultad}, {@code usuario_chequera_geografica} y
 * {@code usuario_chequera_clase_chequera}). A diferencia de {@link ChequerasPorUsuarioService}, que
 * sólo filtra por facultad, una lista vacía en CUALQUIER dimensión significa que el usuario no ve
 * nada por esa dimensión y la consulta devuelve {@link Page#empty()} sin tocar el repositorio.
 *
 * <p>La clase de chequera no es columna de {@code chequera_serie}: se traduce a los
 * {@code tipoChequeraId} de los tipos pertenecientes a las clases asignadas
 * ({@code tipo_chequera.clase_chequera_id}).</p>
 */
@Service
@RequiredArgsConstructor
public class ChequerasPorUsuarioAsignadasService {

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

        List<Integer> geograficaIds = gateway.findGeograficaIdsByUserId(userId).stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (geograficaIds.isEmpty()) {
            return Page.empty(pageable);
        }

        List<Integer> claseChequeraIds = gateway.findClaseChequeraIdsByUserId(userId).stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (claseChequeraIds.isEmpty()) {
            return Page.empty(pageable);
        }

        List<Integer> tipoChequeraIds = gateway.findTipoChequeraIdsByClaseChequeraIds(claseChequeraIds).stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (tipoChequeraIds.isEmpty()) {
            return Page.empty(pageable);
        }

        ChequeraSeriePage chequeras = personaId == null
                ? chequeraRepository.findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn(
                        lectivoId, facultadIds, geograficaIds, tipoChequeraIds, request)
                : chequeraRepository
                        .findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId(
                                lectivoId, facultadIds, geograficaIds, tipoChequeraIds, personaId, documentoId,
                                request);

        List<ChequeraSerie> content = chequeras.content().stream().map(chequera -> {
            var deuda = gateway.calcularDeuda(chequera);
            chequera.setImporteDeuda(deuda.deuda());
            chequera.setCuotasDeuda(deuda.cuotas());
            return chequera;
        }).toList();
        return new PageImpl<>(content, pageable, chequeras.totalElements());
    }
}
