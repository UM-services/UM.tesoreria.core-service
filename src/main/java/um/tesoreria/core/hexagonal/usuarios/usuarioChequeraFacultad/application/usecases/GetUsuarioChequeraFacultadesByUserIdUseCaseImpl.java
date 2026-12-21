package um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.application.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.FacultadResumen;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.model.UsuarioChequeraFacultad;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.in.GetUsuarioChequeraFacultadesByUserIdUseCase;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadCatalogoGateway;
import um.tesoreria.core.hexagonal.usuarios.usuarioChequeraFacultad.domain.ports.out.UsuarioChequeraFacultadRepository;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetUsuarioChequeraFacultadesByUserIdUseCaseImpl implements GetUsuarioChequeraFacultadesByUserIdUseCase {

    private final UsuarioChequeraFacultadRepository repository;
    private final UsuarioChequeraFacultadCatalogoGateway catalogoGateway;

    @Override
    public List<UsuarioChequeraFacultad> getByUserId(Long userId) {
        List<UsuarioChequeraFacultad> asignaciones = repository.findAllByUserId(userId);
        if (asignaciones.isEmpty()) {
            return asignaciones;
        }
        var usuario = catalogoGateway.findUsuario(userId).orElse(null);
        Map<Integer, FacultadResumen> facultades = catalogoGateway.findAllFacultades().stream()
                .filter(facultad -> facultad.getFacultadId() != null)
                .collect(Collectors.toMap(FacultadResumen::getFacultadId, Function.identity(), (a, b) -> a));
        for (UsuarioChequeraFacultad asignacion : asignaciones) {
            asignacion.setUsuario(usuario);
            if (asignacion.getFacultadId() != null) {
                asignacion.setFacultad(facultades.get(asignacion.getFacultadId()));
            }
        }
        return asignaciones;
    }
}
