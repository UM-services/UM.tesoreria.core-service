package um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.model.LectivoTotalImputacion;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.ports.in.FindCuentasImputacionByFacultadesUseCase;
import um.tesoreria.core.hexagonal.contable.lectivoTotalImputacion.domain.ports.out.LectivoTotalImputacionRepository;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class FindCuentasImputacionByFacultadesUseCaseImpl implements FindCuentasImputacionByFacultadesUseCase {

    private final LectivoTotalImputacionRepository repository;

    @Override
    public List<CuentaPorFacultad> findByFacultades(Collection<Integer> facultadIds) {
        if (facultadIds == null || facultadIds.isEmpty()) {
            return List.of();
        }
        var ids = facultadIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return List.of();
        }
        return repository.findAllByFacultadIdIn(ids).stream()
                .filter(fila -> fila.getNumeroCuenta() != null)
                .map(fila -> new CuentaPorFacultad(fila.getFacultadId(), fila.getLectivoId(),
                        fila.getTipoChequeraId(), fila.getProductoId(), fila.getNumeroCuenta()))
                .toList();
    }
}
