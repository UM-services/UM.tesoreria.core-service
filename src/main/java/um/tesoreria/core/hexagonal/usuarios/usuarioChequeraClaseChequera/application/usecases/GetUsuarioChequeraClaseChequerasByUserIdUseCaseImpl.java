package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.ClaseChequeraResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.model.UsuarioChequeraClaseChequera;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.in.GetUsuarioChequeraClaseChequerasByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out.UsuarioChequeraClaseChequeraCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraClaseChequera.domain.ports.out.UsuarioChequeraClaseChequeraRepository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetUsuarioChequeraClaseChequerasByUserIdUseCaseImpl implements GetUsuarioChequeraClaseChequerasByUserIdUseCase {

    private final UsuarioChequeraClaseChequeraRepository repository;
    private final UsuarioChequeraClaseChequeraCatalogoGateway catalogoGateway;

    @Override
    public List<UsuarioChequeraClaseChequera> getByUserId(Long userId) {
        List<UsuarioChequeraClaseChequera> asignaciones = repository.findAllByUserId(userId);
        if (asignaciones.isEmpty()) {
            return asignaciones;
        }
        Map<Integer, ClaseChequeraResumen> clases = catalogoGateway.findAllClasesChequera().stream()
                .filter(clase -> clase.getClaseChequeraId() != null)
                .collect(Collectors.toMap(ClaseChequeraResumen::getClaseChequeraId, Function.identity(), (a, b) -> a));
        for (UsuarioChequeraClaseChequera asignacion : asignaciones) {
            if (asignacion.getClaseChequeraId() != null) {
                asignacion.setClaseChequera(clases.get(asignacion.getClaseChequeraId()));
            }
        }
        return asignaciones;
    }
}
