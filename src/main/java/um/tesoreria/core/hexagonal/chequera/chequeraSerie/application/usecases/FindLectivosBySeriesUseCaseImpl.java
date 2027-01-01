package um.tesoreria.core.hexagonal.chequera.chequeraSerie.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerieLectivo;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.FindLectivosBySeriesUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.out.ChequeraSerieRepository;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class FindLectivosBySeriesUseCaseImpl implements FindLectivosBySeriesUseCase {

    private final ChequeraSerieRepository repository;

    @Override
    public Map<Clave, Integer> findLectivos(Collection<Clave> claves) {
        if (claves == null || claves.isEmpty()) {
            return Map.of();
        }
        List<Clave> distintas = claves.stream().filter(Objects::nonNull).distinct().toList();
        if (distintas.isEmpty()) {
            return Map.of();
        }
        Set<Integer> facultades = new LinkedHashSet<>();
        Set<Integer> tipos = new LinkedHashSet<>();
        Set<Long> series = new LinkedHashSet<>();
        for (Clave clave : distintas) {
            if (clave.facultadId() != null) facultades.add(clave.facultadId());
            if (clave.tipoChequeraId() != null) tipos.add(clave.tipoChequeraId());
            if (clave.chequeraSerieId() != null) series.add(clave.chequeraSerieId());
        }
        if (facultades.isEmpty() || tipos.isEmpty() || series.isEmpty()) {
            return Map.of();
        }
        Map<Clave, Integer> lectivos = new HashMap<>();
        for (ChequeraSerieLectivo fila : repository.findLectivosByClaves(facultades, tipos, series)) {
            lectivos.putIfAbsent(new Clave(fila.facultadId(), fila.tipoChequeraId(), fila.chequeraSerieId()),
                    fila.lectivoId() == null ? 0 : fila.lectivoId());
        }
        return lectivos;
    }
}
